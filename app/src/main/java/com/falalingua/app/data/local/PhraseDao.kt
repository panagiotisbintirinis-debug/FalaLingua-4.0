package com.falalingua.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PhraseDao {

    @Query("SELECT * FROM phrases WHERE languageCode = :languageCode ORDER BY id ASC")
    fun observePhrasesByLanguage(languageCode: String): Flow<List<PhraseEntity>>

    @Query("SELECT * FROM phrases WHERE id = :phraseId LIMIT 1")
    suspend fun getById(phraseId: Int): PhraseEntity?

    @Query("SELECT COUNT(*) FROM phrases")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(phrases: List<PhraseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSingle(phrase: PhraseEntity)

    @Query(
        """
        UPDATE phrases
        SET bestScore = CASE WHEN :score > bestScore THEN :score ELSE bestScore END,
            attemptsCount = attemptsCount + 1,
            srsIntervalDays = :intervalDays,
            nextReviewEpochMs = :nextReviewMs
        WHERE id = :phraseId
        """
    )
    suspend fun updateAttemptWithSrs(
        phraseId: Int,
        score: Int,
        intervalDays: Int,
        nextReviewMs: Long
    )

    @Query("UPDATE phrases SET isFavorite = NOT isFavorite WHERE id = :phraseId")
    suspend fun toggleFavorite(phraseId: Int)
}
