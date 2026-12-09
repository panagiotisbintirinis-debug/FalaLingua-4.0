package com.falalingua.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falalingua.app.data.local.AssetDictionaryLoader
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.data.speech.MultiLanguageSpeechRecognizer
import com.falalingua.app.data.speech.MultiLanguageTtsManager
import com.falalingua.app.data.speech.SpeechRecognitionState
import com.falalingua.app.domain.model.LessonPhrase
import com.falalingua.app.domain.model.MiniStoriesData
import com.falalingua.app.domain.model.MiniStory
import com.falalingua.app.domain.model.PronunciationResult
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.domain.repository.LearningRepository
import com.falalingua.app.domain.util.PronunciationScorer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeDashboardUiState(
    val activeLanguage: TargetLanguage = TargetLanguage.PORTUGUESE_PT,
    val featuredStory: MiniStory? = null,
    val quickPhrases: List<LessonPhrase> = emptyList(),
    val currentQuickIndex: Int = 0,
    val isListeningMic: Boolean = false,
    val livePartialSpeech: String = "",
    val micVolumeDb: Float = 0f,
    val speechError: String? = null,
    val quickPronunciationResult: PronunciationResult? = null,
    val averagePronunciationScore: Int = 0,
    val masteredPhrasesCount: Int = 0,
    val totalPhrasesCount: Int = 0,
    val dictionaryWordCount: Int = 60
) {
    val currentQuickPhrase: LessonPhrase?
        get() = quickPhrases.getOrNull(currentQuickIndex)
}

@HiltViewModel
class HomeDashboardViewModel @Inject constructor(
    private val sessionManager: LanguageSessionManager,
    private val repository: LearningRepository,
    private val dictionaryLoader: AssetDictionaryLoader,
    private val ttsManager: MultiLanguageTtsManager,
    private val speechRecognizer: MultiLanguageSpeechRecognizer
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeDashboardUiState())
    val uiState: StateFlow<HomeDashboardUiState> = _uiState.asStateFlow()

    init {
        @OptIn(ExperimentalCoroutinesApi::class)
        viewModelScope.launch {
            sessionManager.selectedLanguage
                .flatMapLatest { lang ->
                    val story = MiniStoriesData.storiesFor(lang).firstOrNull()
                    val dictCount = dictionaryLoader.entriesFor(lang).size
                    _uiState.update {
                        it.copy(
                            activeLanguage = lang,
                            featuredStory = story,
                            dictionaryWordCount = dictCount,
                            currentQuickIndex = 0,
                            quickPronunciationResult = null,
                            speechError = null
                        )
                    }
                    repository.observeAllPhrases(lang)
                }
                .collect { phrases ->
                    val practiced = phrases.filter { it.attemptsCount > 0 }
                    val avg = if (practiced.isNotEmpty()) {
                        practiced.map { it.bestScore }.average().toInt()
                    } else {
                        0
                    }
                    _uiState.update { state ->
                        val safeIdx = state.currentQuickIndex.coerceIn(0, (phrases.size - 1).coerceAtLeast(0))
                        state.copy(
                            quickPhrases = phrases,
                            currentQuickIndex = safeIdx,
                            averagePronunciationScore = avg,
                            masteredPhrasesCount = phrases.count { it.bestScore >= 80 },
                            totalPhrasesCount = phrases.size
                        )
                    }
                }
        }

        viewModelScope.launch {
            speechRecognizer.state.collect { speechState ->
                when (speechState) {
                    is SpeechRecognitionState.Listening -> {
                        _uiState.update {
                            it.copy(
                                isListeningMic = true,
                                livePartialSpeech = speechState.partialText,
                                micVolumeDb = speechState.rmsDb,
                                speechError = null
                            )
                        }
                    }
                    is SpeechRecognitionState.Error -> {
                        _uiState.update {
                            it.copy(
                                isListeningMic = false,
                                livePartialSpeech = "",
                                micVolumeDb = 0f,
                                speechError = speechState.message
                            )
                        }
                    }
                    is SpeechRecognitionState.Success -> {
                        _uiState.update {
                            it.copy(isListeningMic = false, livePartialSpeech = "", micVolumeDb = 0f)
                        }
                        val phrase = _uiState.value.currentQuickPhrase ?: return@collect
                        val eval = PronunciationScorer.evaluate(
                            target = phrase.targetText,
                            spokenHypotheses = speechState.hypotheses,
                            language = _uiState.value.activeLanguage
                        )
                        _uiState.update { it.copy(quickPronunciationResult = eval) }
                        repository.recordAttempt(phrase.id, eval.accuracyScore, System.currentTimeMillis())
                    }
                    SpeechRecognitionState.Idle -> {
                        _uiState.update { it.copy(isListeningMic = false, micVolumeDb = 0f) }
                    }
                }
            }
        }
    }

    fun playFeaturedStoryIntro() {
        val story = _uiState.value.featuredStory ?: return
        val firstSentence = story.sentences.firstOrNull()?.targetText ?: return
        speechRecognizer.stopListening()
        ttsManager.speak(firstSentence, slow = false)
    }

    fun speakCurrentQuickPhrase(slow: Boolean = false) {
        val phrase = _uiState.value.currentQuickPhrase ?: return
        speechRecognizer.stopListening()
        ttsManager.speak(phrase.targetText, slow = slow)
    }

    fun nextQuickPhrase() {
        val total = _uiState.value.quickPhrases.size
        if (total == 0) return
        speechRecognizer.resetState()
        _uiState.update {
            it.copy(
                currentQuickIndex = (it.currentQuickIndex + 1) % total,
                quickPronunciationResult = null,
                speechError = null
            )
        }
    }

    fun toggleQuickMic() {
        if (_uiState.value.isListeningMic) {
            speechRecognizer.stopListening()
        } else {
            ttsManager.stop()
            _uiState.update { it.copy(quickPronunciationResult = null, speechError = null) }
            speechRecognizer.startListening(_uiState.value.activeLanguage.bcp47Tag)
        }
    }
}
