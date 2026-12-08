package com.falalingua.app.data.session

import android.content.Context
import com.falalingua.app.domain.model.TargetLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    fun selectLanguage(language: TargetLanguage) {
        if (_selectedLanguage.value == language) return
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
        _selectedLanguage.value = language
    }

    companion object {
        private const val KEY_LANGUAGE = "selected_target_language"
    }
}
