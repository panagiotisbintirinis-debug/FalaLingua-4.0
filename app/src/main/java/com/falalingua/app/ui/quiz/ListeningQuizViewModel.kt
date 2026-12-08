package com.falalingua.app.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.data.speech.MultiLanguageTtsManager
import com.falalingua.app.domain.model.LessonPhrase
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.domain.repository.LearningRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuizQuestion(
    val targetPhrase: LessonPhrase,
    val options: List<LessonPhrase>
)

data class ListeningQuizUiState(
    val activeLanguage: TargetLanguage = TargetLanguage.PORTUGUESE_PT,
    val currentQuestion: QuizQuestion? = null,
    val selectedOptionId: Int? = null,
    val isAnswerCorrect: Boolean? = null,
    val streak: Int = 0,
    val totalCorrect: Int = 0,
    val totalAnswered: Int = 0
)

@HiltViewModel
class ListeningQuizViewModel @Inject constructor(
    private val sessionManager: LanguageSessionManager,
    private val repository: LearningRepository,
    private val ttsManager: MultiLanguageTtsManager
) : ViewModel() {

    private var allPhrases: List<LessonPhrase> = emptyList()
    private val _uiState = MutableStateFlow(ListeningQuizUiState())
    val uiState: StateFlow<ListeningQuizUiState> = _uiState.asStateFlow()

    init {
        @OptIn(ExperimentalCoroutinesApi::class)
        viewModelScope.launch {
            sessionManager.selectedLanguage
                .flatMapLatest { lang ->
                    _uiState.update { it.copy(activeLanguage = lang, currentQuestion = null, selectedOptionId = null) }
                    repository.observeAllPhrases(lang)
                }
                .collect { phrases ->
                    allPhrases = phrases
                    if (phrases.size >= 4 && _uiState.value.currentQuestion == null) {
                        loadNextQuestion(autoSpeak = false)
                    }
                }
        }
    }

    fun loadNextQuestion(autoSpeak: Boolean = true) {
        if (allPhrases.size < 4) return
        val target = allPhrases.random()
        val distractors = allPhrases.filter { it.id != target.id }.shuffled().take(3)
        val options = (distractors + target).shuffled()

        _uiState.update {
            it.copy(
                currentQuestion = QuizQuestion(targetPhrase = target, options = options),
                selectedOptionId = null,
                isAnswerCorrect = null
            )
        }

        if (autoSpeak) {
            ttsManager.speak(target.targetText, slow = false)
        }
    }

    fun playPrompt(slow: Boolean) {
        val target = _uiState.value.currentQuestion?.targetPhrase ?: return
        ttsManager.speak(target.targetText, slow = slow)
    }

    fun selectOption(option: LessonPhrase) {
        val state = _uiState.value
        if (state.selectedOptionId != null) return
        val target = state.currentQuestion?.targetPhrase ?: return
        val correct = option.id == target.id

        _uiState.update {
            it.copy(
                selectedOptionId = option.id,
                isAnswerCorrect = correct,
                streak = if (correct) it.streak + 1 else 0,
                totalCorrect = if (correct) it.totalCorrect + 1 else it.totalCorrect,
                totalAnswered = it.totalAnswered + 1
            )
        }
    }
}
