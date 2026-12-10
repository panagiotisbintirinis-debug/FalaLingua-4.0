package com.falalingua.app.domain.util

import com.falalingua.app.domain.model.PronunciationResult
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.domain.model.WordMatch
import java.text.Normalizer
import kotlin.math.max
import kotlin.math.min

object PronunciationScorer {

    fun evaluate(
        target: String,
        spokenHypotheses: List<String>,
        language: TargetLanguage = TargetLanguage.PORTUGUESE_PT
    ): PronunciationResult {
        val validHypotheses = spokenHypotheses.map { it.trim() }.filter { it.isNotBlank() }
        if (validHypotheses.isEmpty()) {
            return PronunciationResult(
                targetText = target,
                recognizedText = "",
                accuracyScore = 0,
                phoneticScore = 0,
                wordMatches = tokenize(target).map { WordMatch(it, false) },
                feedbackMessage = "Δεν ακούστηκε καθαρή ομιλία. Δοκίμασε ξανά πιο κοντά στο μικρόφωνο."
            )
        }

        val normalizedTarget = normalize(target)
        val phoneticTarget = toPhoneticKey(normalizedTarget, language)

        val bestHypothesis = validHypotheses.maxByOrNull { hypothesis ->
            val normH = normalize(hypothesis)
            val lexSim = computeSimilarity(normalizedTarget, normH)
            val phonSim = computeSimilarity(phoneticTarget, toPhoneticKey(normH, language))
            (lexSim * 0.65) + (phonSim * 0.35)
        } ?: validHypotheses.first()

        val normalizedSpoken = normalize(bestHypothesis)
        val lexicalScore = (computeSimilarity(normalizedTarget, normalizedSpoken) * 100).toInt().coerceIn(0, 100)
        val phoneticScore = (computeSimilarity(phoneticTarget, toPhoneticKey(normalizedSpoken, language)) * 100).toInt().coerceIn(0, 100)
        val combinedScore = ((lexicalScore * 0.65) + (phoneticScore * 0.35)).toInt().coerceIn(0, 100)

        val targetRawWords = tokenize(target)
        val spokenWords = normalizedSpoken.split(" ").filter { it.isNotBlank() }

        val wordMatches = targetRawWords.map { rawWord ->
            val cleanWord = normalize(rawWord)
            val phonWord = toPhoneticKey(cleanWord, language)
            val matched = spokenWords.any { spokenWord ->
                computeSimilarity(cleanWord, spokenWord) >= 0.78 ||
                    computeSimilarity(phonWord, toPhoneticKey(spokenWord, language)) >= 0.85
            }
            WordMatch(expectedWord = rawWord, isMatched = matched)
        }

        val tips = buildLanguageTips(wordMatches, language)

        val cityHint = if (language == TargetLanguage.PORTUGUESE_PT) "στη Λισαβόνα" else "στο Παρίσι"
        val feedback = when {
            combinedScore >= 90 -> "Εξαιρετική προφορά! Ακούγεσαι σαν ντόπιος $cityHint."
            combinedScore >= 75 -> "Πολύ καλά! Μικρές λεπτομέρειες στα φωνήεντα (${language.bcp47Tag}) θα το κάνουν τέλειο."
            combinedScore >= 55 -> "Καλή προσπάθεια. Άκουσε την αργή εκφώνηση και επανάλαβε τις κόκκινες λέξεις."
            else -> "Δοκίμασε ξανά δίνοντας έμφαση στον ρυθμό και στον τονισμό κάθε λέξης."
        }

        return PronunciationResult(
            targetText = target,
            recognizedText = bestHypothesis,
            accuracyScore = combinedScore,
            phoneticScore = phoneticScore,
            wordMatches = wordMatches,
            feedbackMessage = feedback,
            phoneticTips = tips
        )
    }

    private fun buildLanguageTips(matches: List<WordMatch>, language: TargetLanguage): List<String> {
        val missed = matches.filter { !it.isMatched }.map { it.expectedWord.lowercase() }
        if (missed.isEmpty()) return emptyList()

        val tips = mutableListOf<String>()
        when (language) {
            TargetLanguage.PORTUGUESE_PT -> {
                if (missed.any { it.contains("ão") || it.contains("õe") || it.contains("ãe") }) {
                    tips.add("Ρινικός ήχος (ão/õe): άφησε τον αέρα να βγει από τη μύτη χωρίς σκληρό «ν».")
                }
                if (missed.any { it.contains("lh") || it.contains("nh") }) {
                    tips.add("Δίφθογγοι lh/nh: προφέρονται παχιά («λι» / «νι»).")
                }
                if (missed.any { it.endsWith("s") || it.endsWith("s?") || it.endsWith("s.") }) {
                    tips.add("Τελικό -s στα pt-PT: ακούγεται παχύ «σ» (σαν «sh»).")
                }
            }
            TargetLanguage.FRENCH_FR -> {
                if (missed.any { it.contains("an") || it.contains("en") || it.contains("on") || it.contains("in") }) {
                    tips.add("Ρινικά φωνήεντα (an/en/on/in): άφησε τον ήχο να βγει ρινικά χωρίς σκληρό «ν».")
                }
                if (missed.any { it.contains("oi") || it.contains("eau") || it.contains("au") }) {
                    tips.add("Γαλλικοί δίφθογγοι: το «oi» ακούγεται «ουά» και τα «au/eau» ακούγονται «ο».")
                }
                if (missed.any { it.endsWith("s") || it.endsWith("t") || it.endsWith("d") || it.endsWith("x") }) {
                    tips.add("Άφωνα τελικά σύμφωνα: στα γαλλικά τα τελικά -s, -t, -d, -x συνήθως δεν προφέρονται.")
                }
            }
        }
        return tips.take(2)
    }

    internal fun toPhoneticKey(normalized: String, language: TargetLanguage): String {
        return when (language) {
            TargetLanguage.PORTUGUESE_PT -> normalized
                .replace("ch", "x")
                .replace("ss", "s")
                .replace("ce", "se")
                .replace("ci", "si")
                .replace("qu", "k")
                .replace("ou", "o")
                .replace("z", "s")
                .replace(Regex("\\bh"), "")
                .replace(Regex("m\\b"), "n")
            TargetLanguage.FRENCH_FR -> normalized
                .replace("eau", "o")
                .replace("au", "o")
                .replace("oi", "wa")
                .replace("ch", "x")
                .replace("ph", "f")
                .replace("qu", "k")
                .replace("ss", "s")
                .replace(Regex("\\bh"), "")
                .replace(Regex("[stdpx]\\b"), "")
        }
    }

    private fun tokenize(text: String): List<String> =
        text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }

    private fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input.lowercase().trim(), Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun computeSimilarity(s1: String, s2: String): Double {
        if (s1 == s2) return 1.0
        val maxLen = max(s1.length, s2.length)
        if (maxLen == 0) return 1.0
        val distance = levenshteinDistance(s1, s2)
        return 1.0 - (distance.toDouble() / maxLen.toDouble())
    }

    private fun levenshteinDistance(s1: String, s2: String): Int {
        val dp = Array(s1.length + 1) { IntArray(s2.length + 1) }
        for (i in 0..s1.length) dp[i][0] = i
        for (j in 0..s2.length) dp[0][j] = j

        for (i in 1..s1.length) {
            for (j in 1..s2.length) {
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                dp[i][j] = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[s1.length][s2.length]
    }
}
