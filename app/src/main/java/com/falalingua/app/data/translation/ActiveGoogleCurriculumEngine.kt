package com.falalingua.app.data.translation

import com.falalingua.app.data.local.AssetDictionaryLoader
import com.falalingua.app.domain.model.DictionaryCategory
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.domain.repository.LearningRepository
import javax.inject.Inject
import javax.inject.Singleton

data class SemanticCheckResult(
    val isMeaningEquivalent: Boolean,
    val backTranslatedGreek: String,
    val explanationGreek: String
)

data class DynamicDrillPrompt(
    val targetSentence: String,
    val greekMeaning: String,
    val sourceRecipe: String
)

@Singleton
class ActiveGoogleCurriculumEngine @Inject constructor(
    private val googleLibrary: GoogleLanguageLibraryManager,
    private val dictionaryLoader: AssetDictionaryLoader,
    private val repository: LearningRepository
) {

    /**
     * Uses Google ML Kit on-device translation to verify whether a learner's spoken alternative
     * conveys the same meaning in Greek as the expected target phrase.
     */
    suspend fun verifySpokenMeaning(
        spokenTargetText: String,
        expectedGreek: String,
        language: TargetLanguage
    ): SemanticCheckResult {
        val cleanSpoken = spokenTargetText.trim()
        if (cleanSpoken.isBlank()) {
            return SemanticCheckResult(false, "", "Δεν εντοπίστηκε ομιλία.")
        }

        val backTranslation = googleLibrary.translate(
            text = cleanSpoken,
            language = language,
            direction = TranslationDirection.TARGET_TO_GREEK
        ).getOrNull() ?: return SemanticCheckResult(
            isMeaningEquivalent = false,
            backTranslatedGreek = "",
            explanationGreek = "Το offline πακέτο Google δεν έχει κατέβει ακόμη — έλεγχος μόνο με φωνητική ακρίβεια."
        )

        val expectedTokens = tokenizeGreek(expectedGreek)
        val actualTokens = tokenizeGreek(backTranslation)
        val overlap = expectedTokens.intersect(actualTokens).size
        val ratio = if (expectedTokens.isEmpty()) 0.0 else overlap.toDouble() / expectedTokens.size.toDouble()

        val equivalent = ratio >= 0.45
        val msg = if (equivalent) {
            "Επιβεβαίωση νοήματος Google ML Kit: «$backTranslation» (Σωστό νόημα!)"
        } else {
            "Η Google μετέφρασε αυτό που είπες ως: «$backTranslation»."
        }
        return SemanticCheckResult(
            isMeaningEquivalent = equivalent,
            backTranslatedGreek = backTranslation,
            explanationGreek = msg
        )
    }

    /**
     * Dynamically synthesizes a fresh practice sentence by combining unlocked vocabulary
     * from the learner's active units and translating it via Google ML Kit.
     */
    suspend fun generateDynamicDrill(
        language: TargetLanguage,
        maxUnlockedUnit: Int
    ): DynamicDrillPrompt? {
        val unlockedWords = dictionaryLoader.entriesFor(language)
            .filter { it.unit <= maxUnlockedUnit.coerceAtLeast(1) }
        if (unlockedWords.isEmpty()) return null

        val sentence = if (language == TargetLanguage.PORTUGUESE_PT) {
            val starters = listOf("Quero", "Preciso de", "Vou", "Posso")
            val foodOrObjects = unlockedWords.filter {
                it.category == DictionaryCategory.FOOD || it.category == DictionaryCategory.HOME_CITY
            }.ifEmpty { unlockedWords }
            val chosen = foodOrObjects.random()
            val art = if (chosen.article in listOf("o", "a")) "${chosen.article} " else ""
            val timeWord = unlockedWords.filter { it.category == DictionaryCategory.DAYS_TIME }
                .randomOrNull()?.word?.lowercase() ?: "hoje"
            val starter = starters.random()
            when (starter) {
                "Vou" -> "Vou para $art${chosen.word.lowercase()} $timeWord."
                "Posso" -> "Posso ter $art${chosen.word.lowercase()}, por favor?"
                else -> "$starter $art${chosen.word.lowercase()} $timeWord."
            }
        } else {
            val starters = listOf("Je voudrais", "Je cherche", "Je vais acheter")
            val chosen = unlockedWords.random()
            val art = if (chosen.article in listOf("le", "la")) "${chosen.article} " else "un "
            "${starters.random()} $art${chosen.word.lowercase()} aujourd'hui."
        }

        val translated = googleLibrary.translate(
            text = sentence,
            language = language,
            direction = TranslationDirection.TARGET_TO_GREEK
        ).getOrElse {
            "Δυναμική πρόταση εξάσκησης (${language.bcp47Tag}) — κατέβασε το offline πακέτο Google για αυτόματη μετάφραση."
        }

        return DynamicDrillPrompt(
            targetSentence = sentence,
            greekMeaning = translated,
            sourceRecipe = "Σύνθεση από Ενότητες 1–$maxUnlockedUnit + Google ML Kit"
        )
    }

    /**
     * Translates any tapped/searched word via Google ML Kit and saves it automatically
     * to the learner's personal SRS Word-Bank.
     */
    suspend fun lookupAndSaveWordToSrs(
        rawWord: String,
        language: TargetLanguage
    ): String {
        val clean = rawWord.trim()
        if (clean.isBlank()) return ""

        val translated = googleLibrary.translate(
            text = clean,
            language = language,
            direction = TranslationDirection.TARGET_TO_GREEK
        ).getOrElse {
            return "Κατέβασε το offline πακέτο Google στην καρτέλα «Επανάληψη & Word-Bank» για άμεση μετάφραση."
        }

        repository.addCustomPhrase(
            language = language,
            targetText = clean,
            greekTranslation = translated,
            phoneticGuide = "Άκουσε την προφορά (${language.bcp47Tag})",
            note = "Αποθηκεύτηκε αυτόματα από ιστορία/ανάγνωση για καθημερινή επανάληψη SRS."
        )
        return translated
    }

    private fun tokenizeGreek(text: String): Set<String> =
        text.lowercase()
            .replace(Regex("[^\\p{L}\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 3 }
            .toSet()
}
