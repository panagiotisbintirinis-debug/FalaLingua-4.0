package com.falalingua.app.data.session

import android.content.Context
import com.falalingua.app.domain.model.TargetLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LanguageSessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("falalingua_prefs", Context.MODE_PRIVATE)

    private val _selectedLanguage = MutableStateFlow(
        TargetLanguage.fromCode(prefs.getString(KEY_LANGUAGE, TargetLanguage.PORTUGUESE_PT.code))
    )
    val selectedLanguage: StateFlow<TargetLanguage> = _selectedLanguage.asStateFlow()

    private val _dailyStreak = MutableStateFlow(computeAndUpdateStreak())
    val dailyStreak: StateFlow<Int> = _dailyStreak.asStateFlow()

    private val _unlockedUnitPt = MutableStateFlow(prefs.getInt(KEY_UNLOCKED_PT, 1).coerceIn(1, 12))
    val unlockedUnitPt: StateFlow<Int> = _unlockedUnitPt.asStateFlow()

    private val _unlockedUnitFr = MutableStateFlow(prefs.getInt(KEY_UNLOCKED_FR, 1).coerceIn(1, 6))
    val unlockedUnitFr: StateFlow<Int> = _unlockedUnitFr.asStateFlow()

    fun selectLanguage(language: TargetLanguage) {
        if (_selectedLanguage.value == language) return
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
        _selectedLanguage.value = language
    }

    fun maxUnlockedUnit(language: TargetLanguage): Int = when (language) {
        TargetLanguage.PORTUGUESE_PT -> _unlockedUnitPt.value
        TargetLanguage.FRENCH_FR -> _unlockedUnitFr.value
    }

    fun completeUnit(language: TargetLanguage, completedUnitNumber: Int) {
        when (language) {
            TargetLanguage.PORTUGUESE_PT -> {
                val next = (completedUnitNumber + 1).coerceIn(_unlockedUnitPt.value, 12)
                if (next > _unlockedUnitPt.value) {
                    prefs.edit().putInt(KEY_UNLOCKED_PT, next).apply()
                    _unlockedUnitPt.value = next
                }
            }
            TargetLanguage.FRENCH_FR -> {
                val next = (completedUnitNumber + 1).coerceIn(_unlockedUnitFr.value, 6)
                if (next > _unlockedUnitFr.value) {
                    prefs.edit().putInt(KEY_UNLOCKED_FR, next).apply()
                    _unlockedUnitFr.value = next
                }
            }
        }
    }

    fun unlockAllUnits(language: TargetLanguage) {
        when (language) {
            TargetLanguage.PORTUGUESE_PT -> {
                prefs.edit().putInt(KEY_UNLOCKED_PT, 12).apply()
                _unlockedUnitPt.value = 12
            }
            TargetLanguage.FRENCH_FR -> {
                prefs.edit().putInt(KEY_UNLOCKED_FR, 6).apply()
                _unlockedUnitFr.value = 6
            }
        }
    }

    private fun computeAndUpdateStreak(): Int {
        val todayDay = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        val lastDay = prefs.getLong(KEY_LAST_ACTIVE_DAY, -1L)
        val savedStreak = prefs.getInt(KEY_STREAK, 0)

        val updated = when {
            lastDay == todayDay -> savedStreak.coerceAtLeast(1)
            lastDay == todayDay - 1L -> (savedStreak + 1).coerceAtLeast(1)
            else -> 1
        }

        prefs.edit()
            .putLong(KEY_LAST_ACTIVE_DAY, todayDay)
            .putInt(KEY_STREAK, updated)
            .apply()

        return updated
    }

    companion object {
        private const val KEY_LANGUAGE = "selected_target_language"
        private const val KEY_STREAK = "daily_streak_count"
        private const val KEY_LAST_ACTIVE_DAY = "last_active_epoch_day"
        private const val KEY_UNLOCKED_PT = "unlocked_unit_pt"
        private const val KEY_UNLOCKED_FR = "unlocked_unit_fr"
    }
}
