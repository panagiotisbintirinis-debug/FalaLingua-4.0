package com.falalingua.app.ui.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falalingua.app.data.local.AssetDictionaryLoader
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.data.speech.MultiLanguageSpeechRecognizer
import com.falalingua.app.data.speech.MultiLanguageTtsManager
import com.falalingua.app.data.speech.SpeechRecognitionState
import com.falalingua.app.data.translation.ActiveGoogleCurriculumEngine
import com.falalingua.app.data.translation.DynamicDrillPrompt
import com.falalingua.app.data.translation.GoogleLanguageLibraryManager
import com.falalingua.app.data.translation.ModelDownloadStatus
import com.falalingua.app.data.translation.TranslationDirection
import com.falalingua.app.domain.model.DictionaryEntry
import com.falalingua.app.domain.model.LessonPhrase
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

enum class ReviewMode(val title: String) {
    SPOKEN_SRS("Spoken SRS"),
    CLINIC("Δύσκολες Προφορές"),
    DYNAMIC_ML("Εργαστήρι Google"),
    WORD_BANK("Word-Bank (540)")
}

data class ReviewAndBankUiState(
    val activeLanguage: TargetLanguage = TargetLanguage.PORTUGUESE_PT,
    val mode: ReviewMode = ReviewMode.SPOKEN_SRS,
    // Spoken SRS & Clinic
    val srsQueue: List<LessonPhrase> = emptyList(),
    val weakPhrases: List<LessonPhrase> = emptyList(),
    val srsIndex: Int = 0,
    val isSrsAnswerRevealed: Boolean = false,
    // Dynamic ML Kit Drill
    val dynamicDrill: DynamicDrillPrompt? = null,
    val isGeneratingDrill: Boolean = false,
    // Word Bank (540 words)
    val selectedUnitFilter: Int = 0, // 0 = All units
    val wordSearchQuery: String = "",
    val filteredWords: List<DictionaryEntry> = emptyList(),
    val totalLanguageWords: Int = 0,
    val modelStatus: ModelDownloadStatus = ModelDownloadStatus.Checking,
    val googleLookupResult: String = "",
    val isLookingUpGoogle: Boolean = false,
    val savedBanner: String? = null,
    // Shared Mic & Evaluation
    val isListeningMic: Boolean = false,
    val livePartialSpeech: String = "",
    val speechError: String? = null,
    val pronunciationResult: PronunciationResult? = null,
    val semanticNote: String? = null
) {
    val activeSrsPhrase: LessonPhrase?
        get() = if (mode == ReviewMode.CLINIC) {
            weakPhrases.getOrNull(srsIndex)
        } else {
            srsQueue.getOrNull(srsIndex)
        }
}

@HiltViewModel
class ReviewAndBankViewModel @Inject constructor(
    private val sessionManager: LanguageSessionManager,
    private val repository: LearningRepository,
    private val dictionaryLoader: AssetDictionaryLoader,
    private val ttsManager: MultiLanguageTtsManager,
    private val speechRecognizer: MultiLanguageSpeechRecognizer,
    private val googleLanguageLibrary: GoogleLanguageLibraryManager,
    private val activeGoogleEngine: ActiveGoogleCurriculumEngine
) : ViewModel() {

    private var allLanguageWords: List<DictionaryEntry> = emptyList()
    private val _uiState = MutableStateFlow(ReviewAndBankUiState())
    val uiState: StateFlow<ReviewAndBankUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            googleLanguageLibrary.modelStatus.collect { st ->
                _uiState.update { it.copy(modelStatus = st) }
            }
        }

        @OptIn(ExperimentalCoroutinesApi::class)
        viewModelScope.launch {
            sessionManager.selectedLanguage
                .flatMapLatest { lang ->
                    allLanguageWords = dictionaryLoader.entriesFor(lang)
                    _uiState.update {
                        it.copy(
                            activeLanguage = lang,
                            totalLanguageWords = allLanguageWords.size,
                            srsIndex = 0,
                            isSrsAnswerRevealed = false,
                            pronunciationResult = null,
                            semanticNote = null,
                            googleLookupResult = "",
                            savedBanner = null
                        )
                    }
                    applyWordFilters()
                    googleLanguageLibrary.refreshModelStatus(lang)
                    repository.observeAllPhrases(lang)
                }
                .collect { phrases ->
                    val now = System.currentTimeMillis()
                    val maxUnit = sessionManager.maxUnlockedUnit(_uiState.value.activeLanguage)
                    val due = phrases.filter { it.unit <= maxUnit && (it.isDueForReview(now) || it.attemptsCount > 0) }
                        .ifEmpty { phrases.filter { it.unit <= maxUnit } }
                    val weak = phrases.filter { it.isWeakPronunciation() }
                    _uiState.update { st ->
                        val activeListSize = if (st.mode == ReviewMode.CLINIC) weak.size else due.size
                        st.copy(
                            srsQueue = due,
                            weakPhrases = weak,
                            srsIndex = st.srsIndex.coerceIn(0, (activeListSize - 1).coerceAtLeast(0))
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
                                speechError = null
                            )
                        }
                    }
                    is SpeechRecognitionState.Error -> {
                        _uiState.update {
                            it.copy(
                                isListeningMic = false,
                                livePartialSpeech = "",
                                speechError = speechState.message
                            )
                        }
                    }
                    is SpeechRecognitionState.Success -> {
                        _uiState.update { it.copy(isListeningMic = false, livePartialSpeech = "") }
                        evaluateSpokenHypotheses(speechState.hypotheses)
                    }
                    SpeechRecognitionState.Idle -> {
                        _uiState.update { it.copy(isListeningMic = false) }
                    }
                }
            }
        }
    }

    fun selectMode(mode: ReviewMode) {
        speechRecognizer.resetState()
        _uiState.update {
            it.copy(
                mode = mode,
                srsIndex = 0,
                isSrsAnswerRevealed = false,
                pronunciationResult = null,
                semanticNote = null,
                speechError = null
            )
        }
        if (mode == ReviewMode.DYNAMIC_ML && _uiState.value.dynamicDrill == null) {
            generateNewDynamicDrill()
        }
    }

    fun speak(text: String, slow: Boolean = false) {
        speechRecognizer.stopListening()
        ttsManager.speak(text, slow = slow)
    }

    fun toggleRevealSrsAnswer() {
        _uiState.update { it.copy(isSrsAnswerRevealed = !it.isSrsAnswerRevealed) }
    }

    fun nextSrsItem() {
        val st = _uiState.value
        val listSize = if (st.mode == ReviewMode.CLINIC) st.weakPhrases.size else st.srsQueue.size
        if (listSize == 0) return
        speechRecognizer.resetState()
        _uiState.update {
            it.copy(
                srsIndex = (it.srsIndex + 1) % listSize,
                isSrsAnswerRevealed = false,
                pronunciationResult = null,
                semanticNote = null,
                speechError = null
            )
        }
    }

    fun toggleMic() {
        if (_uiState.value.isListeningMic) {
            speechRecognizer.stopListening()
        } else {
            ttsManager.stop()
            _uiState.update { it.copy(speechError = null) }
            speechRecognizer.startListening(_uiState.value.activeLanguage.bcp47Tag)
        }
    }

    private fun evaluateSpokenHypotheses(hypotheses: List<String>) {
        val st = _uiState.value
        val lang = st.activeLanguage

        if (st.mode == ReviewMode.DYNAMIC_ML) {
            val drill = st.dynamicDrill ?: return
            val eval = PronunciationScorer.evaluate(drill.targetSentence, hypotheses, lang)
            _uiState.update { it.copy(pronunciationResult = eval) }
            return
        }

        val phrase = st.activeSrsPhrase ?: return
        val eval = PronunciationScorer.evaluate(phrase.targetText, hypotheses, lang)
        _uiState.update {
            it.copy(
                pronunciationResult = eval,
                isSrsAnswerRevealed = true
            )
        }
        viewModelScope.launch {
            val semantic = activeGoogleEngine.verifySpokenMeaning(
                spokenTargetText = eval.recognizedText,
                expectedGreek = phrase.greekTranslation,
                language = lang
            )
            val effectiveScore = if (semantic.isMeaningEquivalent && eval.accuracyScore < 75) {
                78
            } else {
                eval.accuracyScore
            }
            repository.recordAttempt(phrase.id, effectiveScore, System.currentTimeMillis())
            _uiState.update { it.copy(semanticNote = semantic.explanationGreek) }
        }
    }

    fun generateNewDynamicDrill() {
        val lang = _uiState.value.activeLanguage
        val maxUnit = sessionManager.maxUnlockedUnit(lang)
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGeneratingDrill = true,
                    pronunciationResult = null,
                    semanticNote = null
                )
            }
            val drill = activeGoogleEngine.generateDynamicDrill(lang, maxUnit)
            _uiState.update { it.copy(dynamicDrill = drill, isGeneratingDrill = false) }
            if (drill != null) {
                ttsManager.speak(drill.targetSentence, slow = true)
            }
        }
    }

    // --- Word Bank (540 words) ---
    fun selectUnitFilter(unit: Int) {
        _uiState.update { it.copy(selectedUnitFilter = unit) }
        applyWordFilters()
    }

    fun updateWordSearch(query: String) {
        _uiState.update {
            it.copy(
                wordSearchQuery = query,
                googleLookupResult = "",
                savedBanner = null
            )
        }
        applyWordFilters()
    }

    private fun applyWordFilters() {
        val st = _uiState.value
        val q = st.wordSearchQuery.trim().lowercase()
        val filtered = allLanguageWords.filter { entry ->
            val unitOk = st.selectedUnitFilter == 0 || entry.unit == st.selectedUnitFilter
            val queryOk = q.isBlank() ||
                entry.word.lowercase().contains(q) ||
                entry.greekTranslation.lowercase().contains(q) ||
                entry.phoneticGuide.lowercase().contains(q)
            unitOk && queryOk
        }
        _uiState.update { it.copy(filteredWords = filtered) }
    }

    fun downloadOfflinePack() {
        viewModelScope.launch {
            googleLanguageLibrary.downloadLanguagePack(_uiState.value.activeLanguage)
        }
    }

    fun lookupAndSaveWordWithGoogle() {
        val st = _uiState.value
        val q = st.wordSearchQuery.trim()
        if (q.isBlank()) return
        val hasGreek = q.any { it in 'Ͱ'..'Ͽ' || it in 'ἀ'..'῿' }
        val dir = if (hasGreek) TranslationDirection.GREEK_TO_TARGET else TranslationDirection.TARGET_TO_GREEK

        viewModelScope.launch {
            _uiState.update { it.copy(isLookingUpGoogle = true, savedBanner = null) }
            val res = googleLanguageLibrary.translate(q, st.activeLanguage, dir)
            res.onSuccess { translated ->
                val (target, el) = if (dir == TranslationDirection.GREEK_TO_TARGET) translated to q else q to translated
                repository.addCustomPhrase(
                    language = st.activeLanguage,
                    targetText = target,
                    greekTranslation = el,
                    phoneticGuide = "Άκουσε την προφορά (${st.activeLanguage.bcp47Tag})",
                    note = "Αποθηκεύτηκε από το Word-Bank (Google ML Kit)."
                )
                _uiState.update {
                    it.copy(
                        isLookingUpGoogle = false,
                        googleLookupResult = translated,
                        savedBanner = "Προστέθηκε στο Spoken SRS: «$target» ($el)"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLookingUpGoogle = false,
                        googleLookupResult = err.localizedMessage ?: "Αποτυχία μετάφρασης."
                    )
                }
            }
        }
    }
}
