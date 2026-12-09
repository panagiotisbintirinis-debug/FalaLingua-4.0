package com.falalingua.app.ui.foundations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falalingua.app.data.local.AssetDictionaryLoader
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.data.speech.MultiLanguageSpeechRecognizer
import com.falalingua.app.data.speech.MultiLanguageTtsManager
import com.falalingua.app.data.speech.SpeechRecognitionState
import com.falalingua.app.domain.model.AlphabetSoundItem
import com.falalingua.app.domain.model.AlphabetSoundsData
import com.falalingua.app.domain.model.DictionaryCategory
import com.falalingua.app.domain.model.DictionaryEntry
import com.falalingua.app.domain.model.PronunciationResult
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.domain.util.PronunciationScorer
import com.falalingua.app.domain.util.SpellingChecker
import com.falalingua.app.domain.util.SpellingEvaluation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class FoundationStage(val title: String) {
    ALPHABET("1. Αλφάβητο"),
    WORDS("2. Λέξεις"),
    SPELLING("3. Ορθογραφία")
}

enum class SpellingInputMode(val title: String) {
    TILES("Πλακίδια Γραμμάτων"),
    KEYBOARD("Πληκτρολόγιο")
}

data class LetterTile(
    val id: Int,
    val char: Char
)

data class FoundationsUiState(
    val activeLanguage: TargetLanguage = TargetLanguage.PORTUGUESE_PT,
    val stage: FoundationStage = FoundationStage.ALPHABET,
    val alphabetItems: List<AlphabetSoundItem> = emptyList(),
    val selectedCategory: DictionaryCategory = DictionaryCategory.BASICS,
    val words: List<DictionaryEntry> = emptyList(),
    val currentWordIndex: Int = 0,
    val showWordMeaning: Boolean = true,
    val isListeningMic: Boolean = false,
    val livePartialSpeech: String = "",
    val speechError: String? = null,
    val wordPronunciationResult: PronunciationResult? = null,
    // Spelling state
    val spellingMode: SpellingInputMode = SpellingInputMode.TILES,
    val spellingEntry: DictionaryEntry? = null,
    val scrambledTiles: List<LetterTile> = emptyList(),
    val selectedTiles: List<LetterTile> = emptyList(),
    val typedSpelling: String = "",
    val accentHelperChars: List<String> = emptyList(),
    val spellingEvaluation: SpellingEvaluation? = null,
    val spellingStreak: Int = 0,
    val spellingCorrectCount: Int = 0
) {
    val currentWord: DictionaryEntry?
        get() = words.getOrNull(currentWordIndex)
}

@HiltViewModel
class FoundationsViewModel @Inject constructor(
    private val sessionManager: LanguageSessionManager,
    private val dictionaryLoader: AssetDictionaryLoader,
    private val ttsManager: MultiLanguageTtsManager,
    private val speechRecognizer: MultiLanguageSpeechRecognizer
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoundationsUiState())
    val uiState: StateFlow<FoundationsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.selectedLanguage.collect { lang ->
                loadForLanguage(lang, _uiState.value.selectedCategory)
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
                        val word = _uiState.value.currentWord ?: return@collect
                        val eval = PronunciationScorer.evaluate(
                            target = word.word,
                            spokenHypotheses = speechState.hypotheses,
                            language = _uiState.value.activeLanguage
                        )
                        _uiState.update { it.copy(wordPronunciationResult = eval) }
                    }
                    SpeechRecognitionState.Idle -> {
                        _uiState.update { it.copy(isListeningMic = false) }
                    }
                }
            }
        }
    }

    private fun loadForLanguage(language: TargetLanguage, category: DictionaryCategory) {
        val allWords = dictionaryLoader.entriesFor(language)
        val filtered = if (category == DictionaryCategory.ALL) {
            allWords
        } else {
            allWords.filter { it.category == category }
        }
        val firstSpelling = filtered.firstOrNull() ?: allWords.firstOrNull()
        _uiState.update {
            it.copy(
                activeLanguage = language,
                alphabetItems = AlphabetSoundsData.itemsFor(language),
                accentHelperChars = AlphabetSoundsData.accentCharsFor(language),
                selectedCategory = category,
                words = filtered,
                currentWordIndex = 0,
                wordPronunciationResult = null,
                speechError = null
            )
        }
        if (firstSpelling != null) {
            prepareSpellingEntry(firstSpelling, autoSpeak = false)
        }
    }

    fun selectStage(stage: FoundationStage) {
        speechRecognizer.resetState()
        _uiState.update { it.copy(stage = stage) }
    }

    fun selectCategory(category: DictionaryCategory) {
        loadForLanguage(_uiState.value.activeLanguage, category)
    }

    fun speak(text: String, slow: Boolean = false) {
        speechRecognizer.stopListening()
        ttsManager.speak(text, slow = slow)
    }

    fun toggleWordMeaning() {
        _uiState.update { it.copy(showWordMeaning = !it.showWordMeaning) }
    }

    fun nextWord() {
        val total = _uiState.value.words.size
        if (total == 0) return
        _uiState.update {
            it.copy(
                currentWordIndex = (it.currentWordIndex + 1) % total,
                wordPronunciationResult = null,
                speechError = null
            )
        }
    }

    fun previousWord() {
        val total = _uiState.value.words.size
        if (total == 0) return
        _uiState.update {
            val prev = if (it.currentWordIndex - 1 < 0) total - 1 else it.currentWordIndex - 1
            it.copy(
                currentWordIndex = prev,
                wordPronunciationResult = null,
                speechError = null
            )
        }
    }

    fun toggleWordMic() {
        if (_uiState.value.isListeningMic) {
            speechRecognizer.stopListening()
        } else {
            ttsManager.stop()
            _uiState.update { it.copy(wordPronunciationResult = null, speechError = null) }
            speechRecognizer.startListening(_uiState.value.activeLanguage.bcp47Tag)
        }
    }

    // --- Spelling Trainer ---
    fun selectSpellingMode(mode: SpellingInputMode) {
        _uiState.update {
            it.copy(
                spellingMode = mode,
                selectedTiles = emptyList(),
                typedSpelling = "",
                spellingEvaluation = null
            )
        }
    }

    private fun prepareSpellingEntry(entry: DictionaryEntry, autoSpeak: Boolean) {
        val tiles = entry.word.mapIndexed { idx, ch -> LetterTile(idx, ch) }.shuffled()
        _uiState.update {
            it.copy(
                spellingEntry = entry,
                scrambledTiles = tiles,
                selectedTiles = emptyList(),
                typedSpelling = "",
                spellingEvaluation = null
            )
        }
        if (autoSpeak) {
            ttsManager.speak(entry.word, slow = false)
        }
    }

    fun nextSpellingWord() {
        val pool = _uiState.value.words.ifEmpty { dictionaryLoader.entriesFor(_uiState.value.activeLanguage) }
        if (pool.isEmpty()) return
        val currentId = _uiState.value.spellingEntry?.id
        val next = pool.filter { it.id != currentId }.randomOrNull() ?: pool.first()
        prepareSpellingEntry(next, autoSpeak = true)
    }

    fun tapScrambledTile(tile: LetterTile) {
        if (_uiState.value.spellingEvaluation != null) return
        _uiState.update { state ->
            if (state.selectedTiles.any { it.id == tile.id }) state
            else state.copy(selectedTiles = state.selectedTiles + tile)
        }
    }

    fun removeSelectedTile(tile: LetterTile) {
        if (_uiState.value.spellingEvaluation != null) return
        _uiState.update { state ->
            state.copy(selectedTiles = state.selectedTiles.filterNot { it.id == tile.id })
        }
    }

    fun clearSpellingInput() {
        _uiState.update {
            it.copy(
                selectedTiles = emptyList(),
                typedSpelling = "",
                spellingEvaluation = null
            )
        }
    }

    fun updateTypedSpelling(text: String) {
        _uiState.update { it.copy(typedSpelling = text, spellingEvaluation = null) }
    }

    fun appendAccentChar(ch: String) {
        _uiState.update { it.copy(typedSpelling = it.typedSpelling + ch, spellingEvaluation = null) }
    }

    fun checkSpelling() {
        val state = _uiState.value
        val expected = state.spellingEntry?.word ?: return
        val userAttempt = if (state.spellingMode == SpellingInputMode.TILES) {
            state.selectedTiles.map { it.char }.joinToString("")
        } else {
            state.typedSpelling
        }
        val eval = SpellingChecker.check(expected, userAttempt)
        _uiState.update {
            it.copy(
                spellingEvaluation = eval,
                spellingStreak = if (eval.isExactCorrect) it.spellingStreak + 1 else 0,
                spellingCorrectCount = if (eval.isExactCorrect) it.spellingCorrectCount + 1 else it.spellingCorrectCount
            )
        }
    }
}
