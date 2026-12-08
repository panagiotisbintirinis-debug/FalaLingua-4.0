package com.falalingua.app.domain.model

import java.util.Locale

enum class TargetLanguage(
    val code: String,
    val bcp47Tag: String,
    val mlKitCode: String,
    val flagEmoji: String,
    val shortLabel: String,
    val greekDisplayName: String,
    val sampleVoiceSentence: String
) {
    PORTUGUESE_PT(
        code = "PORTUGUESE_PT",
        bcp47Tag = "pt-PT",
        mlKitCode = "pt",
        flagEmoji = "🇵🇹",
        shortLabel = "Πορτογαλικά",
        greekDisplayName = "Ευρωπαϊκά Πορτογαλικά (pt-PT)",
        sampleVoiceSentence = "Olá! Esta é a minha voz de português europeu."
    ),
    FRENCH_FR(
        code = "FRENCH_FR",
        bcp47Tag = "fr-FR",
        mlKitCode = "fr",
        flagEmoji = "🇫🇷",
        shortLabel = "Γαλλικά",
        greekDisplayName = "Γαλλικά (fr-FR)",
        sampleVoiceSentence = "Bonjour ! Voici ma voix en français."
    );

    fun toLocale(): Locale = when (this) {
        PORTUGUESE_PT -> Locale("pt", "PT")
        FRENCH_FR -> Locale("fr", "FR")
    }

    companion object {
        fun fromCode(code: String?): TargetLanguage =
            entries.find { it.code == code } ?: PORTUGUESE_PT
    }
}
