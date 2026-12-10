package com.falalingua.app.ui.guide

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.data.speech.MultiLanguageTtsManager
import com.falalingua.app.data.speech.VoiceOption
import com.falalingua.app.domain.model.MultiLanguagePhoneticsData
import com.falalingua.app.domain.model.PhoneticRule
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.domain.repository.LearningRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class ProgressAndGuideUiState(
    val activeLanguage: TargetLanguage = TargetLanguage.PORTUGUESE_PT,
    val totalPhrases: Int = 0,
    val masteredCount: Int = 0,
    val dueForReviewCount: Int = 0,
    val averageBestScore: Int = 0,
    val isTtsReady: Boolean = false,
    val isVoiceMissing: Boolean = false,
    val autoBoostVolume: Boolean = true,
    val availableVoices: List<VoiceOption> = emptyList(),
    val selectedVoiceId: String? = null,
    val phoneticRules: List<PhoneticRule> = emptyList()
)

@HiltViewModel
class ProgressAndGuideViewModel @Inject constructor(
    private val sessionManager: LanguageSessionManager,
    private val repository: LearningRepository,
    private val ttsManager: MultiLanguageTtsManager
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val phrasesForActiveLanguage = sessionManager.selectedLanguage.flatMapLatest { lang ->
        repository.observeAllPhrases(lang)
    }

    val uiState: StateFlow<ProgressAndGuideUiState> = combine(
        sessionManager.selectedLanguage,
        phrasesForActiveLanguage,
        ttsManager.availableVoices,
        ttsManager.selectedVoiceId,
        combine(ttsManager.isReady, ttsManager.isActiveVoiceMissing, ttsManager.autoBoostVolume) { r, m, b ->
            Triple(r, m, b)
        }
    ) { lang, phrases, voices, selectedVoice, ttsTriple ->
        val now = System.currentTimeMillis()
        val practiced = phrases.filter { it.attemptsCount > 0 }
        val avg = if (practiced.isNotEmpty()) {
            practiced.map { it.bestScore }.average().toInt()
        } else {
            0
        }
        ProgressAndGuideUiState(
            activeLanguage = lang,
            totalPhrases = phrases.size,
            masteredCount = phrases.count { it.bestScore >= 80 },
            dueForReviewCount = phrases.count { it.isDueForReview(now) },
            averageBestScore = avg,
            isTtsReady = ttsTriple.first,
            isVoiceMissing = ttsTriple.second,
            autoBoostVolume = ttsTriple.third,
            availableVoices = voices,
            selectedVoiceId = selectedVoice,
            phoneticRules = MultiLanguagePhoneticsData.rulesFor(lang)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProgressAndGuideUiState()
    )

    fun selectVoice(voiceId: String) {
        ttsManager.selectVoice(voiceId)
        ttsManager.speak(uiState.value.activeLanguage.sampleVoiceSentence, slow = false)
    }

    fun testVoiceLoud() {
        ttsManager.boostVolumeToMaxNow()
        ttsManager.speak(uiState.value.activeLanguage.sampleVoiceSentence, slow = false)
    }

    fun toggleAutoBoostVolume(enabled: Boolean) {
        ttsManager.setAutoBoostVolume(enabled)
    }

    fun openSystemTtsSettings() {
        ttsManager.openTtsInstallSettings()
    }

    fun speakExample(text: String, slow: Boolean) {
        ttsManager.speak(text, slow = slow)
    }
}
