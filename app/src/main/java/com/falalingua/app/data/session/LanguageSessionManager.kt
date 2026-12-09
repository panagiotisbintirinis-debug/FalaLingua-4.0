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

    fun selectLanguage(language: TargetLanguage) {
        if (_selectedLanguage.value == language) return
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
        _selectedLanguage.value = language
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
    }
}
