package com.falalingua.app.domain.model

data class LessonPhrase(
    val id: Int,
    val language: TargetLanguage,
    val unit: Int = 1,
    val category: LessonCategory,
    val level: CefrLevel,
    val targetText: String,
    val phoneticGuide: String,
    val phoneticXray: String = "",
    val cognitiveBridge: String = "",
    val greekTranslation: String,
    val culturalNote: String,
    val bestScore: Int = 0,
    val attemptsCount: Int = 0,
    val isFavorite: Boolean = false,
    val isCustomUserPhrase: Boolean = false,
    val srsIntervalDays: Int = 0,
    val nextReviewEpochMs: Long = 0L
) {
    fun isDueForReview(nowMs: Long): Boolean =
        attemptsCount > 0 && nextReviewEpochMs <= nowMs && bestScore < 95

    fun isWeakPronunciation(): Boolean =
        attemptsCount > 0 && bestScore < 80
}

enum class CefrLevel(val code: String) {
    A1("A1"),
    A2("A2"),
    B1("B1")
}

enum class LessonCategory(val displayTitle: String) {
    ALL("Όλα"),
    DUE_TODAY("Επανάληψη"),
    FAVORITES("Αγαπημένα"),
    CUSTOM("Δικές μου"),
    GREETINGS("Χαιρετισμοί"),
    CAFE_FOOD("Καφέ & Φαγητό"),
    TRAVEL("Μετακινήσεις"),
    DAILY_LIFE("Καθημερινότητα"),
    HEALTH_SHOPPING("Αγορές & Υγεία"),
    WORK_SOCIAL("Πανεπιστήμιο & Κοινωνικά")
}
