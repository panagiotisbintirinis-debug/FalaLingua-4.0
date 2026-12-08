package com.falalingua.app.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.data.speech.MultiLanguageTtsManager
import com.falalingua.app.domain.model.LessonPhrase
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.domain.repository.LearningRepository
import com.falalingua.app.domain.util.AdaptiveSpeedCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class QuizMode(val title: String) {
    MULTIPLE_CHOICE("Πολλαπλή Επιλογή"),
    WORD_BANK("Συναρμολόγηση (Word-Bank)")
}

data class WordToken(
    val id: Int,
    val text: String
)

data class QuizQuestion(
    val targetPhrase: LessonPhrase,
    val options: List<LessonPhrase>,
    val expectedWords: List<String>,
    val scrambledBank: List<WordToken>
)

data class ListeningQuizUiState(
    val activeLanguage: TargetLanguage = TargetLanguage.PORTUGUESE_PT,
    val mode: QuizMode = QuizMode.MULTIPLE_CHOICE,
    val currentQuestion: QuizQuestion? = null,
    val selectedOptionId: Int? = null,
    val assembledWords: List<WordToken> = emptyList(),
    val isAnswerChecked: Boolean = false,
    val isAnswerCorrect: Boolean? = null,
    val streak: Int = 0,
    val totalCorrect: Int = 0,
    val totalAnswered: Int = 0,
    val adaptiveSpeedEnabled: Boolean = true
) {
    val activeSpeechRate: Float
        get() = if (adaptiveSpeedEnabled) AdaptiveSpeedCalculator.rateForStreak(streak) else 0.98f

    val activeSpeedLabel: String
        get() = AdaptiveSpeedCalculator.labelForRate(activeSpeechRate)
}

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
                    _uiState.update {
                        it.copy(
                            activeLanguage = lang,
                            currentQuestion = null,
                            selectedOptionId = null,
                            assembledWords = emptyList(),
                            isAnswerChecked = false,
                            isAnswerCorrect = null
                        )
                    }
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

    fun selectMode(mode: QuizMode) {
        _uiState.update {
            it.copy(
                mode = mode,
                selectedOptionId = null,
                assembledWords = emptyList(),
                isAnswerChecked = false,
                isAnswerCorrect = null
            )
        }
    }

    fun toggleAdaptiveSpeed() {
        _uiState.update { it.copy(adaptiveSpeedEnabled = !it.adaptiveSpeedEnabled) }
    }

    fun loadNextQuestion(autoSpeak: Boolean = true) {
        if (allPhrases.size < 4) return
        val target = allPhrases.random()
        val distractors = allPhrases.filter { it.id != target.id }.shuffled().take(3)
        val options = (distractors + target).shuffled()

        val cleanWords = target.targetText
            .replace(Regex("[.,?!¡¿]"), "")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        val scrambled = cleanWords.mapIndexed { idx, w -> WordToken(idx, w) }.shuffled()

        _uiState.update {
            it.copy(
                currentQuestion = QuizQuestion(
                    targetPhrase = target,
                    options = options,
                    expectedWords = cleanWords,
                    scrambledBank = scrambled
                ),
                selectedOptionId = null,
                assembledWords = emptyList(),
                isAnswerChecked = false,
                isAnswerCorrect = null
            )
        }

        if (autoSpeak) {
            ttsManager.speakWithRate(target.targetText, _uiState.value.activeSpeechRate)
        }
    }

    fun playPrompt(forceSlow: Boolean = false) {
        val target = _uiState.value.currentQuestion?.targetPhrase ?: return
        val rate = if (forceSlow) 0.65f else _uiState.value.activeSpeechRate
        ttsManager.speakWithRate(target.targetText, rate)
    }

    fun selectOption(option: LessonPhrase) {
        val state = _uiState.value
        if (state.isAnswerChecked) return
        val target = state.currentQuestion?.targetPhrase ?: return
        val correct = option.id == target.id

        _uiState.update {
            it.copy(
                selectedOptionId = option.id,
                isAnswerChecked = true,
                isAnswerCorrect = correct,
                streak = if (correct) it.streak + 1 else 0,
                totalCorrect = if (correct) it.totalCorrect + 1 else it.totalCorrect,
                totalAnswered = it.totalAnswered + 1
            )
        }
    }

    fun addWordToken(token: WordToken) {
        if (_uiState.value.isAnswerChecked) return
        _uiState.update { state ->
            if (state.assembledWords.any { it.id == token.id }) state
            else state.copy(assembledWords = state.assembledWords + token)
        }
    }

    fun removeWordToken(token: WordToken) {
        if (_uiState.value.isAnswerChecked) return
        _uiState.update { state ->
            state.copy(assembledWords = state.assembledWords.filterNot { it.id == token.id })
        }
    }

    fun clearAssembledWords() {
        if (_uiState.value.isAnswerChecked) return
        _uiState.update { it.copy(assembledWords = emptyList()) }
    }

    fun checkWordBankAnswer() {
        val state = _uiState.value
        if (state.isAnswerChecked) return
        val expected = state.currentQuestion?.expectedWords ?: return
        val actual = state.assembledWords.map { it.text }
        val correct = expected.map { it.lowercase() } == actual.map { it.lowercase() }

        _uiState.update {
            it.copy(
                isAnswerChecked = true,
                isAnswerCorrect = correct,
                streak = if (correct) it.streak + 1 else 0,
                totalCorrect = if (correct) it.totalCorrect + 1 else it.totalCorrect,
                totalAnswered = it.totalAnswered + 1
            )
        }
    }
}
