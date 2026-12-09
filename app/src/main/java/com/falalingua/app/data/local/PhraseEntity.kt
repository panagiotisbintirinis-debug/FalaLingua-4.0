package com.falalingua.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.falalingua.app.domain.model.CefrLevel
import com.falalingua.app.domain.model.LessonCategory
import com.falalingua.app.domain.model.LessonPhrase
import com.falalingua.app.domain.model.TargetLanguage

@Entity(tableName = "phrases")
data class PhraseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val languageCode: String,
    val unitNumber: Int = 1,
    val categoryName: String,
    val levelCode: String,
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
    fun toDomain(): LessonPhrase = LessonPhrase(
        id = id,
        language = TargetLanguage.fromCode(languageCode),
        unit = unitNumber,
        category = LessonCategory.entries.find { it.name == categoryName } ?: LessonCategory.GREETINGS,
        level = CefrLevel.entries.find { it.code == levelCode } ?: CefrLevel.A1,
        targetText = targetText,
        phoneticGuide = phoneticGuide,
        phoneticXray = phoneticXray,
        cognitiveBridge = cognitiveBridge,
        greekTranslation = greekTranslation,
        culturalNote = culturalNote,
        bestScore = bestScore,
        attemptsCount = attemptsCount,
        isFavorite = isFavorite,
        isCustomUserPhrase = isCustomUserPhrase,
        srsIntervalDays = srsIntervalDays,
        nextReviewEpochMs = nextReviewEpochMs
    )
}
