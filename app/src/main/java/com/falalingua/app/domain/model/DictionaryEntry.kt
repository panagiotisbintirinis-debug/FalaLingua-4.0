package com.falalingua.app.domain.model

enum class DictionaryCategory(val displayTitle: String) {
    ALL("Όλα"),
    BASICS("Βασικά"),
    FOOD("Φαγητό"),
    NUMBERS("Αριθμοί"),
    DAYS_TIME("Χρόνος"),
    HOME_CITY("Σπίτι & Πόλη"),
    VERBS("Ρήματα")
}

data class DictionaryEntry(
    val id: Int,
    val language: TargetLanguage,
    val unit: Int = 1,
    val category: DictionaryCategory,
    val word: String,
    val article: String,
    val partOfSpeech: String,
    val phoneticGuide: String,
    val phoneticXray: String = "",
    val cognitiveBridge: String = "",
    val greekTranslation: String,
    val exampleSentence: String
) {
    val displayWithArticle: String
        get() = if (article.isBlank()) word else if (article.endsWith("'")) "$article$word" else "$article $word"
}
