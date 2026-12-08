package com.falalingua.app.ui.stories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.data.speech.MultiLanguageTtsManager
import com.falalingua.app.data.translation.GoogleLanguageLibraryManager
import com.falalingua.app.data.translation.TranslationDirection
import com.falalingua.app.domain.model.MiniStoriesData
import com.falalingua.app.domain.model.MiniStory
import com.falalingua.app.domain.model.TargetLanguage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StoriesUiState(
    val activeLanguage: TargetLanguage = TargetLanguage.PORTUGUESE_PT,
    val stories: List<MiniStory> = emptyList(),
    val selectedStory: MiniStory? = null,
    val showTranslations: Boolean = false,
    val speechRate: Float = 0.90f,
    val tappedWord: String? = null,
    val tappedWordTranslation: String? = null,
    val isTranslatingWord: Boolean = false,
    val selectedAnswers: Map<String, Int> = emptyMap()
)

@HiltViewModel
class StoriesViewModel @Inject constructor(
    private val sessionManager: LanguageSessionManager,
    private val ttsManager: MultiLanguageTtsManager,
    private val googleLanguageLibrary: GoogleLanguageLibraryManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(StoriesUiState())
    val uiState: StateFlow<StoriesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.selectedLanguage.collect { lang ->
                val list = MiniStoriesData.storiesFor(lang)
                _uiState.value = StoriesUiState(
                    activeLanguage = lang,
                    stories = list,
                    selectedStory = list.firstOrNull()
                )
            }
        }
    }

    fun selectStory(story: MiniStory) {
        ttsManager.stop()
        _uiState.update {
            it.copy(
                selectedStory = story,
                tappedWord = null,
                tappedWordTranslation = null,
                selectedAnswers = emptyMap()
            )
        }
    }

    fun toggleTranslations() {
        _uiState.update { it.copy(showTranslations = !it.showTranslations) }
    }

    fun setSpeechRate(rate: Float) {
        _uiState.update { it.copy(speechRate = rate) }
    }

    fun playFullStory() {
        val story = _uiState.value.selectedStory ?: return
        val fullText = story.sentences.joinToString(" ") { it.targetText }
        ttsManager.speakWithRate(fullText, _uiState.value.speechRate)
    }

    fun playSentence(text: String) {
        ttsManager.speakWithRate(text, _uiState.value.speechRate)
    }

    fun onWordTapped(rawWord: String) {
        val cleanWord = rawWord.replace(Regex("[^\\p{L}'-]"), "").trim()
        if (cleanWord.isBlank()) return

        ttsManager.speakWithRate(cleanWord, 0.85f)
        _uiState.update {
            it.copy(
                tappedWord = cleanWord,
                tappedWordTranslation = null,
                isTranslatingWord = true
            )
        }

        viewModelScope.launch {
            val result = googleLanguageLibrary.translate(
                text = cleanWord,
                language = _uiState.value.activeLanguage,
                direction = TranslationDirection.TARGET_TO_GREEK
            )
            _uiState.update { state ->
                state.copy(
                    isTranslatingWord = false,
                    tappedWordTranslation = result.getOrElse {
                        "Κατέβασε το offline πακέτο Google στην καρτέλα «Google» για άμεση μετάφραση λέξης."
                    }
                )
            }
        }
    }

    fun selectAnswer(questionId: String, optionIndex: Int) {
        _uiState.update { state ->
            state.copy(selectedAnswers = state.selectedAnswers + (questionId to optionIndex))
        }
    }
}
