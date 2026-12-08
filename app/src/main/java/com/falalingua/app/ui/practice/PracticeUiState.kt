package com.falalingua.app.ui.practice

import com.falalingua.app.domain.model.LessonCategory
import com.falalingua.app.domain.model.LessonPhrase
import com.falalingua.app.domain.model.PronunciationResult
import com.falalingua.app.domain.model.TargetLanguage

data class PracticeUiState(
    val activeLanguage: TargetLanguage = TargetLanguage.PORTUGUESE_PT,
    val selectedCategory: LessonCategory = LessonCategory.ALL,
    val searchQuery: String = "",
    val showTranslation: Boolean = true,
    val typedInput: String = "",
    val phrases: List<LessonPhrase> = emptyList(),
    val currentIndex: Int = 0,
    val isTtsReady: Boolean = false,
    val isSpeakingAudio: Boolean = false,
    val isVoiceMissing: Boolean = false,
    val isListeningMic: Boolean = false,
    val livePartialSpeech: String = "",
    val micVolumeDb: Float = 0f,
    val speechErrorMessage: String? = null,
    val pronunciationResult: PronunciationResult? = null
) {
    val currentPhrase: LessonPhrase?
        get() = phrases.getOrNull(currentIndex)

    val completedCount: Int
        get() = phrases.count { it.bestScore >= 80 }
}
