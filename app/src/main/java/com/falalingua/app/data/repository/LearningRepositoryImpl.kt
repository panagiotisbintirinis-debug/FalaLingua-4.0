package com.falalingua.app.data.repository

import com.falalingua.app.data.local.AssetPhraseLoader
import com.falalingua.app.data.local.PhraseDao
import com.falalingua.app.data.local.PhraseEntity
import com.falalingua.app.domain.model.CefrLevel
import com.falalingua.app.domain.model.LessonCategory
import com.falalingua.app.domain.model.LessonPhrase
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.domain.repository.LearningRepository
import com.falalingua.app.domain.util.SrsScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LearningRepositoryImpl @Inject constructor(
    private val phraseDao: PhraseDao,
    private val assetLoader: AssetPhraseLoader
) : LearningRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        scope.launch {
            if (phraseDao.count() == 0) {
                val seed = assetLoader.loadInitialPhrases()
                if (seed.isNotEmpty()) {
                    phraseDao.insertAll(seed)
                }
            }
        }
    }

    override fun observeAllPhrases(language: TargetLanguage): Flow<List<LessonPhrase>> =
        phraseDao.observePhrasesByLanguage(language.code).map { list -> list.map { it.toDomain() } }

    override fun observePhrases(
        language: TargetLanguage,
        category: LessonCategory,
        searchQuery: String,
        nowMs: Long
    ): Flow<List<LessonPhrase>> {
        val cleanQuery = searchQuery.trim().lowercase()
        return phraseDao.observePhrasesByLanguage(language.code).map { entities ->
            entities.map { it.toDomain() }
                .filter { phrase ->
                    val matchesCategory = when (category) {
                        LessonCategory.ALL -> true
                        LessonCategory.DUE_TODAY -> phrase.isDueForReview(nowMs) || phrase.attemptsCount == 0
                        LessonCategory.FAVORITES -> phrase.isFavorite
                        LessonCategory.CUSTOM -> phrase.isCustomUserPhrase
                        else -> phrase.category == category
                    }
                    val matchesSearch = if (cleanQuery.isBlank()) {
                        true
                    } else {
                        phrase.targetText.lowercase().contains(cleanQuery) ||
                            phrase.greekTranslation.lowercase().contains(cleanQuery) ||
                            phrase.phoneticGuide.lowercase().contains(cleanQuery)
                    }
                    matchesCategory && matchesSearch
                }
        }
    }

    override suspend fun recordAttempt(phraseId: Int, newScore: Int, nowMs: Long) {
        val current = phraseDao.getById(phraseId)
        val schedule = SrsScheduler.computeNextSchedule(
            currentIntervalDays = current?.srsIntervalDays ?: 0,
            score = newScore,
            nowMs = nowMs
        )
        phraseDao.updateAttemptWithSrs(
            phraseId = phraseId,
            score = newScore,
            intervalDays = schedule.nextIntervalDays,
            nextReviewMs = schedule.nextReviewEpochMs
        )
    }

    override suspend fun toggleFavorite(phraseId: Int) {
        phraseDao.toggleFavorite(phraseId)
    }

    override suspend fun addCustomPhrase(
        language: TargetLanguage,
        targetText: String,
        greekTranslation: String,
        phoneticGuide: String,
        note: String
    ) {
        phraseDao.insertSingle(
            PhraseEntity(
                id = 0,
                languageCode = language.code,
                unitNumber = 1,
                categoryName = LessonCategory.CUSTOM.name,
                levelCode = CefrLevel.A2.code,
                targetText = targetText.trim(),
                phoneticGuide = phoneticGuide.trim().ifBlank { "Άκουσε την προφορά (${language.bcp47Tag})" },
                greekTranslation = greekTranslation.trim(),
                culturalNote = note.trim().ifBlank { "Αποθηκεύτηκε αυτόματα στο Word-Bank (Google ML Kit)." },
                isFavorite = true,
                isCustomUserPhrase = true,
                attemptsCount = 1,
                bestScore = 50,
                srsIntervalDays = 1,
                nextReviewEpochMs = System.currentTimeMillis()
            )
        )
    }
}
