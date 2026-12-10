package com.falalingua.app.domain.repository

import com.falalingua.app.domain.model.LessonCategory
import com.falalingua.app.domain.model.LessonPhrase
import com.falalingua.app.domain.model.TargetLanguage
import kotlinx.coroutines.flow.Flow

interface LearningRepository {
    fun observeAllPhrases(language: TargetLanguage): Flow<List<LessonPhrase>>
    fun observePhrases(
        language: TargetLanguage,
        category: LessonCategory,
        searchQuery: String,
        nowMs: Long
    ): Flow<List<LessonPhrase>>
    suspend fun recordAttempt(phraseId: Int, newScore: Int, nowMs: Long)
    suspend fun toggleFavorite(phraseId: Int)
    suspend fun addCustomPhrase(
        language: TargetLanguage,
        targetText: String,
        greekTranslation: String,
        phoneticGuide: String,
        note: String
    )
}
