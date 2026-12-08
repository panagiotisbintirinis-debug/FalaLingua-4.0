package com.falalingua.app.ui.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.data.speech.MultiLanguageSpeechRecognizer
import com.falalingua.app.data.speech.MultiLanguageTtsManager
import com.falalingua.app.data.speech.SpeechRecognitionState
import com.falalingua.app.domain.model.LessonCategory
import com.falalingua.app.domain.model.LessonPhrase
import com.falalingua.app.domain.model.PronunciationResult
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.domain.repository.LearningRepository
import com.falalingua.app.domain.util.PronunciationScorer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PracticeViewModel @Inject constructor(
    private val sessionManager: LanguageSessionManager,
    private val repository: LearningRepository,
    private val ttsManager: MultiLanguageTtsManager,
    private val speechRecognizer: MultiLanguageSpeechRecognizer
) : ViewModel() {

    private val selectedCategory = MutableStateFlow(LessonCategory.ALL)
    private val searchQuery = MutableStateFlow("")
    private val showTranslation = MutableStateFlow(true)
    private val typedInput = MutableStateFlow("")
    private val currentIndex = MutableStateFlow(0)
    private val lastResult = MutableStateFlow<PronunciationResult?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val phrasesFlow = combine(
        sessionManager.selectedLanguage,
        selectedCategory,
        searchQuery
    ) { lang, cat, query ->
        Triple(lang, cat, query)
    }.flatMapLatest { (lang, cat, query) ->
        repository.observePhrases(lang, cat, query, System.currentTimeMillis())
    }

    private val coreControlsFlow = combine(
        sessionManager.selectedLanguage,
        selectedCategory,
        searchQuery,
        showTranslation,
        typedInput
    ) { lang, cat, query, showTrans, typed ->
        CoreControls(lang, cat, query, showTrans, typed)
    }

    val uiState: StateFlow<PracticeUiState> = combine(
        coreControlsFlow,
        currentIndex,
        phrasesFlow,
        ttsManager.isReady,
        ttsManager.isSpeaking,
        ttsManager.isActiveVoiceMissing,
        speechRecognizer.state,
        lastResult
    ) { values ->
        val controls = values[0] as CoreControls
        val idx = values[1] as Int
        @Suppress("UNCHECKED_CAST")
        val phrases = values[2] as List<LessonPhrase>
        val ttsReady = values[3] as Boolean
        val speaking = values[4] as Boolean
        val voiceMissing = values[5] as Boolean
        val speechState = values[6] as SpeechRecognitionState
        val result = values[7] as PronunciationResult?

        val safeIndex = idx.coerceIn(0, (phrases.size - 1).coerceAtLeast(0))

        PracticeUiState(
            activeLanguage = controls.activeLanguage,
            selectedCategory = controls.selectedCategory,
            searchQuery = controls.searchQuery,
            showTranslation = controls.showTranslation,
            typedInput = controls.typedInput,
            phrases = phrases,
            currentIndex = safeIndex,
            isTtsReady = ttsReady,
            isSpeakingAudio = speaking,
            isVoiceMissing = voiceMissing,
            isListeningMic = speechState is SpeechRecognitionState.Listening,
            livePartialSpeech = (speechState as? SpeechRecognitionState.Listening)?.partialText.orEmpty(),
            micVolumeDb = (speechState as? SpeechRecognitionState.Listening)?.rmsDb ?: 0f,
            speechErrorMessage = (speechState as? SpeechRecognitionState.Error)?.message,
            pronunciationResult = result
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PracticeUiState()
    )

    init {
        viewModelScope.launch {
            sessionManager.selectedLanguage.collect {
                currentIndex.value = 0
                lastResult.value = null
                typedInput.value = ""
                speechRecognizer.resetState()
            }
        }
        viewModelScope.launch {
            speechRecognizer.state.collect { state ->
                if (state is SpeechRecognitionState.Success) {
                    evaluateHypotheses(state.hypotheses)
                }
            }
        }
    }

    private suspend fun evaluateHypotheses(hypotheses: List<String>) {
        val targetPhrase = uiState.value.currentPhrase ?: return
        val evaluated = PronunciationScorer.evaluate(
            target = targetPhrase.targetText,
            spokenHypotheses = hypotheses,
            language = uiState.value.activeLanguage
        )
        lastResult.value = evaluated
        repository.recordAttempt(targetPhrase.id, evaluated.accuracyScore, System.currentTimeMillis())
    }

    fun selectCategory(category: LessonCategory) {
        selectedCategory.value = category
        currentIndex.value = 0
        lastResult.value = null
        typedInput.value = ""
        speechRecognizer.resetState()
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
        currentIndex.value = 0
        lastResult.value = null
    }

    fun toggleTranslationVisibility() {
        showTranslation.value = !showTranslation.value
    }

    fun updateTypedInput(value: String) {
        typedInput.value = value
    }

    fun submitTypedAnswer() {
        val input = typedInput.value.trim()
        if (input.isBlank()) return
        viewModelScope.launch {
            evaluateHypotheses(listOf(input))
            typedInput.value = ""
        }
    }

    fun toggleFavoriteCurrent() {
        val phraseId = uiState.value.currentPhrase?.id ?: return
        viewModelScope.launch {
            repository.toggleFavorite(phraseId)
        }
    }

    fun playAudio(slow: Boolean) {
        val text = uiState.value.currentPhrase?.targetText ?: return
        speechRecognizer.stopListening()
        ttsManager.speak(text = text, slow = slow)
    }

    fun toggleMicrophone() {
        if (uiState.value.isListeningMic) {
            speechRecognizer.stopListening()
        } else {
            ttsManager.stop()
            lastResult.value = null
            speechRecognizer.startListening(uiState.value.activeLanguage.bcp47Tag)
        }
    }

    fun nextPhrase() {
        val total = uiState.value.phrases.size
        if (total == 0) return
        currentIndex.value = (currentIndex.value + 1) % total
        lastResult.value = null
        typedInput.value = ""
        speechRecognizer.resetState()
    }

    fun previousPhrase() {
        val total = uiState.value.phrases.size
        if (total == 0) return
        currentIndex.value = if (currentIndex.value - 1 < 0) total - 1 else currentIndex.value - 1
        lastResult.value = null
        typedInput.value = ""
        speechRecognizer.resetState()
    }

    fun openTtsSettings() {
        ttsManager.openTtsInstallSettings()
    }

    override fun onCleared() {
        super.onCleared()
        speechRecognizer.destroyRecognizer()
    }

    private data class CoreControls(
        val activeLanguage: TargetLanguage,
        val selectedCategory: LessonCategory,
        val searchQuery: String,
        val showTranslation: Boolean,
        val typedInput: String
    )
}
