package com.falalingua.app.ui.dialogue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.data.speech.MultiLanguageSpeechRecognizer
import com.falalingua.app.data.speech.MultiLanguageTtsManager
import com.falalingua.app.data.speech.SpeechRecognitionState
import com.falalingua.app.domain.model.ChatMessage
import com.falalingua.app.domain.model.DialogueScenario
import com.falalingua.app.domain.model.DialogueScenariosData
import com.falalingua.app.domain.util.PronunciationScorer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class DialogueViewModel @Inject constructor(
    private val sessionManager: LanguageSessionManager,
    private val ttsManager: MultiLanguageTtsManager,
    private val speechRecognizer: MultiLanguageSpeechRecognizer
) : ViewModel() {

    private val _uiState = MutableStateFlow(DialogueUiState())
    val uiState: StateFlow<DialogueUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.selectedLanguage.collect { lang ->
                val scenarios = DialogueScenariosData.scenariosFor(lang)
                val first = scenarios.firstOrNull()
                if (first != null) {
                    startScenario(first, autoSpeak = false)
                }
            }
        }

        viewModelScope.launch {
            speechRecognizer.state.collect { speechState ->
                when (speechState) {
                    is SpeechRecognitionState.Listening -> {
                        _uiState.update {
                            it.copy(
                                isListening = true,
                                livePartialText = speechState.partialText,
                                errorMessage = null
                            )
                        }
                    }
                    is SpeechRecognitionState.Error -> {
                        _uiState.update {
                            it.copy(
                                isListening = false,
                                livePartialText = "",
                                errorMessage = speechState.message
                            )
                        }
                    }
                    is SpeechRecognitionState.Success -> {
                        _uiState.update { it.copy(isListening = false, livePartialText = "") }
                        handleUserSpeechResult(speechState.hypotheses)
                    }
                    SpeechRecognitionState.Idle -> {
                        _uiState.update { it.copy(isListening = false) }
                    }
                }
            }
        }
    }

    fun startScenario(scenario: DialogueScenario, autoSpeak: Boolean = true) {
        speechRecognizer.resetState()
        val firstTurn = scenario.turns.firstOrNull()
        val initialMessages = if (firstTurn != null) {
            listOf(
                ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    targetText = firstTurn.npcTargetText,
                    translationOrFeedback = firstTurn.npcGreekTranslation
                )
            )
        } else {
            emptyList()
        }

        _uiState.value = DialogueUiState(
            activeLanguage = scenario.language,
            availableScenarios = DialogueScenariosData.scenariosFor(scenario.language),
            selectedScenario = scenario,
            currentStepIndex = 0,
            messages = initialMessages,
            isScenarioCompleted = false
        )

        if (autoSpeak && firstTurn != null) {
            ttsManager.speak(firstTurn.npcTargetText, slow = false)
        }
    }

    fun toggleHint() {
        _uiState.update { it.copy(showHint = !it.showHint) }
    }

    fun updateTypedReply(text: String) {
        _uiState.update { it.copy(typedReply = text) }
    }

    fun submitTypedReply() {
        val text = _uiState.value.typedReply.trim()
        if (text.isBlank()) return
        _uiState.update { it.copy(typedReply = "") }
        handleUserSpeechResult(listOf(text))
    }

    fun replayNpcLine(text: String, slow: Boolean = false) {
        speechRecognizer.stopListening()
        ttsManager.speak(text, slow = slow)
    }

    fun toggleRecording() {
        if (_uiState.value.isListening) {
            speechRecognizer.stopListening()
        } else {
            ttsManager.stop()
            speechRecognizer.startListening(_uiState.value.activeLanguage.bcp47Tag)
        }
    }

    private fun handleUserSpeechResult(hypotheses: List<String>) {
        val currentState = _uiState.value
        val scenario = currentState.selectedScenario ?: return
        val turn = currentState.activeTurn ?: return

        val candidateTargets = listOf(turn.expectedUserTarget) + turn.alternativeAcceptedPhrases
        val bestEval = candidateTargets
            .map { target -> PronunciationScorer.evaluate(target, hypotheses, currentState.activeLanguage) }
            .maxByOrNull { it.accuracyScore } ?: return

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            targetText = bestEval.recognizedText.ifBlank { "…" },
            translationOrFeedback = bestEval.feedbackMessage,
            score = bestEval.accuracyScore
        )

        val updatedMessages = currentState.messages + userMsg

        if (bestEval.accuracyScore >= 60) {
            val nextIndex = currentState.currentStepIndex + 1
            val nextTurn = scenario.turns.getOrNull(nextIndex)

            if (nextTurn != null) {
                val npcMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    targetText = nextTurn.npcTargetText,
                    translationOrFeedback = nextTurn.npcGreekTranslation
                )
                _uiState.update {
                    it.copy(
                        currentStepIndex = nextIndex,
                        messages = updatedMessages + npcMsg,
                        errorMessage = null
                    )
                }
                viewModelScope.launch {
                    delay(450)
                    ttsManager.speak(nextTurn.npcTargetText, slow = false)
                }
            } else {
                _uiState.update {
                    it.copy(
                        messages = updatedMessages,
                        isScenarioCompleted = true,
                        errorMessage = null
                    )
                }
            }
        } else {
            _uiState.update {
                it.copy(
                    messages = updatedMessages,
                    errorMessage = "Χρειάζεται τουλάχιστον 60% ακρίβεια για να συνεχίσει ο διάλογος. Δοκίμασε ξανά!"
                )
            }
        }
    }
}
