package com.falalingua.app.ui.translate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.data.speech.MultiLanguageTtsManager
import com.falalingua.app.data.translation.GoogleLanguageLibraryManager
import com.falalingua.app.data.translation.ModelDownloadStatus
import com.falalingua.app.data.translation.TranslationDirection
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.domain.repository.LearningRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GoogleTranslateUiState(
    val activeLanguage: TargetLanguage = TargetLanguage.PORTUGUESE_PT,
    val inputText: String = "",
    val translatedText: String = "",
    val direction: TranslationDirection = TranslationDirection.GREEK_TO_TARGET,
    val modelStatus: ModelDownloadStatus = ModelDownloadStatus.Checking,
    val isTranslating: Boolean = false,
    val savedConfirmation: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class GoogleTranslateViewModel @Inject constructor(
    private val sessionManager: LanguageSessionManager,
    private val googleLanguageLibrary: GoogleLanguageLibraryManager,
    private val ttsManager: MultiLanguageTtsManager,
    private val repository: LearningRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GoogleTranslateUiState())
    val uiState: StateFlow<GoogleTranslateUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            googleLanguageLibrary.modelStatus.collect { status ->
                _uiState.update { it.copy(modelStatus = status) }
            }
        }
        viewModelScope.launch {
            sessionManager.selectedLanguage.collect { lang ->
                _uiState.update {
                    it.copy(
                        activeLanguage = lang,
                        translatedText = "",
                        savedConfirmation = null,
                        errorMessage = null
                    )
                }
                googleLanguageLibrary.refreshModelStatus(lang)
            }
        }
    }

    fun updateInput(text: String) {
        _uiState.update { it.copy(inputText = text, savedConfirmation = null, errorMessage = null) }
    }

    fun swapDirection() {
        val next = if (_uiState.value.direction == TranslationDirection.GREEK_TO_TARGET) {
            TranslationDirection.TARGET_TO_GREEK
        } else {
            TranslationDirection.GREEK_TO_TARGET
        }
        _uiState.update {
            it.copy(
                direction = next,
                inputText = it.translatedText,
                translatedText = "",
                savedConfirmation = null,
                errorMessage = null
            )
        }
    }

    fun downloadOfflinePack() {
        viewModelScope.launch {
            googleLanguageLibrary.downloadLanguagePack(_uiState.value.activeLanguage)
        }
    }

    fun translateNow() {
        val state = _uiState.value
        val query = state.inputText.trim()
        if (query.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isTranslating = true, errorMessage = null, savedConfirmation = null) }
            val result = googleLanguageLibrary.translate(query, state.activeLanguage, state.direction)
            result.onSuccess { translated ->
                _uiState.update {
                    it.copy(
                        translatedText = translated,
                        isTranslating = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isTranslating = false,
                        errorMessage = err.localizedMessage ?: "Αποτυχία μετάφρασης."
                    )
                }
            }
        }
    }

    fun speakTargetResult(slow: Boolean) {
        val state = _uiState.value
        val targetText = if (state.direction == TranslationDirection.GREEK_TO_TARGET) {
            state.translatedText
        } else {
            state.inputText
        }
        if (targetText.isNotBlank()) {
            ttsManager.speak(targetText, slow = slow)
        }
    }

    fun saveToPracticeDeck() {
        val state = _uiState.value
        if (state.inputText.isBlank() || state.translatedText.isBlank()) return

        val (targetText, elText) = if (state.direction == TranslationDirection.GREEK_TO_TARGET) {
            state.translatedText to state.inputText
        } else {
            state.inputText to state.translatedText
        }

        viewModelScope.launch {
            repository.addCustomPhrase(
                language = state.activeLanguage,
                targetText = targetText,
                greekTranslation = elText,
                phoneticGuide = "Άκουσε την προφορά (${state.activeLanguage.bcp47Tag}) με Google TTS",
                note = "Αποθηκεύτηκε από τη Βιβλιοθήκη Γλώσσας Google (ML Kit)."
            )
            _uiState.update {
                it.copy(savedConfirmation = "Αποθηκεύτηκε στις «Δικές μου» (${state.activeLanguage.shortLabel}) για εξάσκηση & SRS!")
            }
        }
    }
}
