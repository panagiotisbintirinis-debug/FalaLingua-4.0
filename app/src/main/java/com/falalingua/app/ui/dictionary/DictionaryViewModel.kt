package com.falalingua.app.ui.dictionary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falalingua.app.data.local.AssetDictionaryLoader
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.data.speech.MultiLanguageTtsManager
import com.falalingua.app.data.translation.GoogleLanguageLibraryManager
import com.falalingua.app.data.translation.ModelDownloadStatus
import com.falalingua.app.data.translation.TranslationDirection
import com.falalingua.app.domain.model.DictionaryCategory
import com.falalingua.app.domain.model.DictionaryEntry
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.domain.repository.LearningRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DictionaryUiState(
    val activeLanguage: TargetLanguage = TargetLanguage.PORTUGUESE_PT,
    val searchQuery: String = "",
    val selectedCategory: DictionaryCategory = DictionaryCategory.ALL,
    val entries: List<DictionaryEntry> = emptyList(),
    val direction: TranslationDirection = TranslationDirection.GREEK_TO_TARGET,
    val modelStatus: ModelDownloadStatus = ModelDownloadStatus.Checking,
    val isTranslating: Boolean = false,
    val googleTranslationResult: String = "",
    val translationError: String? = null,
    val savedBanner: String? = null
)

@HiltViewModel
class DictionaryViewModel @Inject constructor(
    private val sessionManager: LanguageSessionManager,
    private val dictionaryLoader: AssetDictionaryLoader,
    private val ttsManager: MultiLanguageTtsManager,
    private val googleLanguageLibrary: GoogleLanguageLibraryManager,
    private val repository: LearningRepository
) : ViewModel() {

    private var allLanguageEntries: List<DictionaryEntry> = emptyList()
    private val _uiState = MutableStateFlow(DictionaryUiState())
    val uiState: StateFlow<DictionaryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            googleLanguageLibrary.modelStatus.collect { status ->
                _uiState.update { it.copy(modelStatus = status) }
            }
        }
        viewModelScope.launch {
            sessionManager.selectedLanguage.collect { lang ->
                allLanguageEntries = dictionaryLoader.entriesFor(lang)
                _uiState.update {
                    it.copy(
                        activeLanguage = lang,
                        googleTranslationResult = "",
                        translationError = null,
                        savedBanner = null
                    )
                }
                applyFilters()
                googleLanguageLibrary.refreshModelStatus(lang)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                googleTranslationResult = "",
                translationError = null,
                savedBanner = null
            )
        }
        applyFilters()
    }

    fun selectCategory(category: DictionaryCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
        applyFilters()
    }

    private fun applyFilters() {
        val state = _uiState.value
        val q = state.searchQuery.trim().lowercase()
        val filtered = allLanguageEntries.filter { entry ->
            val catOk = state.selectedCategory == DictionaryCategory.ALL || entry.category == state.selectedCategory
            val qOk = q.isBlank() ||
                entry.word.lowercase().contains(q) ||
                entry.greekTranslation.lowercase().contains(q) ||
                entry.phoneticGuide.lowercase().contains(q)
            catOk && qOk
        }
        _uiState.update { it.copy(entries = filtered) }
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
                googleTranslationResult = "",
                translationError = null
            )
        }
    }

    fun downloadOfflinePack() {
        viewModelScope.launch {
            googleLanguageLibrary.downloadLanguagePack(_uiState.value.activeLanguage)
        }
    }

    fun translateQueryWithGoogle() {
        val state = _uiState.value
        val q = state.searchQuery.trim()
        if (q.isBlank()) return

        // Auto-detect direction if user typed Greek letters
        val hasGreek = q.any { it in '\u0370'..'\u03FF' || it in '\u1F00'..'\u1FFF' }
        val effectiveDir = if (hasGreek) TranslationDirection.GREEK_TO_TARGET else TranslationDirection.TARGET_TO_GREEK

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    direction = effectiveDir,
                    isTranslating = true,
                    translationError = null,
                    savedBanner = null
                )
            }
            val res = googleLanguageLibrary.translate(q, state.activeLanguage, effectiveDir)
            res.onSuccess { translated ->
                _uiState.update { it.copy(googleTranslationResult = translated, isTranslating = false) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isTranslating = false,
                        translationError = err.localizedMessage ?: "Αποτυχία μετάφρασης."
                    )
                }
            }
        }
    }

    fun speak(text: String, slow: Boolean = false) {
        ttsManager.speak(text, slow = slow)
    }

    fun saveEntryToMyDeck(entry: DictionaryEntry) {
        viewModelScope.launch {
            repository.addCustomPhrase(
                language = entry.language,
                targetText = entry.word,
                greekTranslation = entry.greekTranslation,
                phoneticGuide = entry.phoneticGuide,
                note = "Από το Λεξικό • Παράδειγμα: ${entry.exampleSentence}"
            )
            _uiState.update { it.copy(savedBanner = "Η λέξη «${entry.word}» αποθηκεύτηκε στις «Δικές μου»!") }
        }
    }

    fun saveGoogleResultToMyDeck() {
        val state = _uiState.value
        if (state.searchQuery.isBlank() || state.googleTranslationResult.isBlank()) return
        val (target, el) = if (state.direction == TranslationDirection.GREEK_TO_TARGET) {
            state.googleTranslationResult to state.searchQuery
        } else {
            state.searchQuery to state.googleTranslationResult
        }
        viewModelScope.launch {
            repository.addCustomPhrase(
                language = state.activeLanguage,
                targetText = target,
                greekTranslation = el,
                phoneticGuide = "Άκουσε την προφορά (${state.activeLanguage.bcp47Tag})",
                note = "Αποθηκεύτηκε από το Λεξικό Google (ML Kit)."
            )
            _uiState.update { it.copy(savedBanner = "Αποθηκεύτηκε στις «Δικές μου» για εξάσκηση!") }
        }
    }
}
