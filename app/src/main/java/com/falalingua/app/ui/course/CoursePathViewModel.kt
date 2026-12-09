package com.falalingua.app.ui.course

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falalingua.app.data.local.AssetDictionaryLoader
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.data.speech.MultiLanguageSpeechRecognizer
import com.falalingua.app.data.speech.MultiLanguageTtsManager
import com.falalingua.app.data.speech.SpeechRecognitionState
import com.falalingua.app.data.translation.ActiveGoogleCurriculumEngine
import com.falalingua.app.domain.model.AlphabetSoundsData
import com.falalingua.app.domain.model.ChatMessage
import com.falalingua.app.domain.model.CurriculumUnit
import com.falalingua.app.domain.model.DictionaryEntry
import com.falalingua.app.domain.model.ErasmusCurriculumData
import com.falalingua.app.domain.model.LessonPhrase
import com.falalingua.app.domain.model.PronunciationResult
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.domain.repository.LearningRepository
import com.falalingua.app.domain.util.PronunciationScorer
import com.falalingua.app.domain.util.SpellingChecker
import com.falalingua.app.domain.util.SpellingEvaluation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

enum class UnitLessonStage(val title: String) {
    RULE_AND_BRIDGE("1. Κανόνας"),
    EAR_AND_SPEAK("2. Αυτί & Ομιλία"),
    SPELLING("3. Ορθογραφία"),
    DIALOGUE("4. Διάλογος")
}

data class UnitLetterTile(
    val id: Int,
    val char: Char
)

data class CoursePathUiState(
    val activeLanguage: TargetLanguage = TargetLanguage.PORTUGUESE_PT,
    val units: List<CurriculumUnit> = emptyList(),
    val maxUnlockedUnit: Int = 1,
    val allPhrases: List<LessonPhrase> = emptyList(),
    val activeUnit: CurriculumUnit? = null,
    val stage: UnitLessonStage = UnitLessonStage.RULE_AND_BRIDGE,
    // Unit content
    val unitWords: List<DictionaryEntry> = emptyList(),
    val unitPhrases: List<LessonPhrase> = emptyList(),
    val currentDrillIndex: Int = 0,
    val isTextRevealed: Boolean = false,
    val hasSpokenCurrentItem: Boolean = false,
    val isListeningMic: Boolean = false,
    val livePartialSpeech: String = "",
    val micVolumeDb: Float = 0f,
    val speechError: String? = null,
    val pronunciationResult: PronunciationResult? = null,
    val semanticVerificationNote: String? = null,
    // Spelling state
    val spellingIndex: Int = 0,
    val scrambledTiles: List<UnitLetterTile> = emptyList(),
    val selectedTiles: List<UnitLetterTile> = emptyList(),
    val typedSpelling: String = "",
    val useKeyboardSpelling: Boolean = false,
    val accentHelperChars: List<String> = emptyList(),
    val spellingEvaluation: SpellingEvaluation? = null,
    // Unit Dialogue state
    val dialogueTurnIndex: Int = 0,
    val dialogueMessages: List<ChatMessage> = emptyList(),
    val dialogueCompleted: Boolean = false,
    val showDialogueHint: Boolean = false,
    val typedDialogueReply: String = ""
) {
    val currentDrillPhrase: LessonPhrase?
        get() = unitPhrases.getOrNull(currentDrillIndex)

    val currentSpellingWord: DictionaryEntry?
        get() = unitWords.getOrNull(spellingIndex)
}

@HiltViewModel
class CoursePathViewModel @Inject constructor(
    private val sessionManager: LanguageSessionManager,
    private val repository: LearningRepository,
    private val dictionaryLoader: AssetDictionaryLoader,
    private val ttsManager: MultiLanguageTtsManager,
    private val speechRecognizer: MultiLanguageSpeechRecognizer,
    private val activeGoogleEngine: ActiveGoogleCurriculumEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(CoursePathUiState())
    val uiState: StateFlow<CoursePathUiState> = _uiState.asStateFlow()

    init {
        @OptIn(ExperimentalCoroutinesApi::class)
        viewModelScope.launch {
            sessionManager.selectedLanguage
                .flatMapLatest { lang ->
                    val units = ErasmusCurriculumData.unitsFor(lang)
                    _uiState.update {
                        it.copy(
                            activeLanguage = lang,
                            units = units,
                            maxUnlockedUnit = sessionManager.maxUnlockedUnit(lang),
                            accentHelperChars = AlphabetSoundsData.accentCharsFor(lang),
                            activeUnit = null
                        )
                    }
                    repository.observeAllPhrases(lang)
                }
                .collect { phrases ->
                    _uiState.update { state ->
                        val unitPhrases = state.activeUnit?.let { u ->
                            phrases.filter { it.unit == u.unitNumber }
                        } ?: emptyList()
                        state.copy(
                            allPhrases = phrases,
                            unitPhrases = unitPhrases,
                            maxUnlockedUnit = sessionManager.maxUnlockedUnit(state.activeLanguage)
                        )
                    }
                }
        }

        viewModelScope.launch {
            sessionManager.unlockedUnitPt.collect { unlocked ->
                if (_uiState.value.activeLanguage == TargetLanguage.PORTUGUESE_PT) {
                    _uiState.update { it.copy(maxUnlockedUnit = unlocked) }
                }
            }
        }

        viewModelScope.launch {
            sessionManager.unlockedUnitFr.collect { unlocked ->
                if (_uiState.value.activeLanguage == TargetLanguage.FRENCH_FR) {
                    _uiState.update { it.copy(maxUnlockedUnit = unlocked) }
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
                        if (_uiState.value.stage == UnitLessonStage.DIALOGUE) {
                            handleDialogueSpeech(speechState.hypotheses)
                        } else {
                            handleEarAndSpeakSpeech(speechState.hypotheses)
                        }
                    }
                    SpeechRecognitionState.Idle -> {
                        _uiState.update { it.copy(isListeningMic = false, micVolumeDb = 0f) }
                    }
                }
            }
        }
    }

    fun openUnit(unit: CurriculumUnit) {
        if (unit.unitNumber > _uiState.value.maxUnlockedUnit) return
        val lang = _uiState.value.activeLanguage
        val words = dictionaryLoader.entriesForUnit(lang, unit.unitNumber)
        val phrases = _uiState.value.allPhrases.filter { it.unit == unit.unitNumber }
        val firstTurn = unit.dialogueScenario.turns.firstOrNull()
        val initialChat = if (firstTurn != null) {
            listOf(
                ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    targetText = firstTurn.npcTargetText,
                    translationOrFeedback = firstTurn.npcGreekTranslation
                )
            )
        } else emptyList()

        val firstWord = words.firstOrNull()
        val tiles = firstWord?.word?.mapIndexed { i, c -> UnitLetterTile(i, c) }?.shuffled().orEmpty()

        speechRecognizer.resetState()
        _uiState.update {
            it.copy(
                activeUnit = unit,
                stage = UnitLessonStage.RULE_AND_BRIDGE,
                unitWords = words,
                unitPhrases = phrases,
                currentDrillIndex = 0,
                isTextRevealed = false,
                hasSpokenCurrentItem = false,
                pronunciationResult = null,
                semanticVerificationNote = null,
                speechError = null,
                spellingIndex = 0,
                scrambledTiles = tiles,
                selectedTiles = emptyList(),
                typedSpelling = "",
                spellingEvaluation = null,
                dialogueTurnIndex = 0,
                dialogueMessages = initialChat,
                dialogueCompleted = false,
                showDialogueHint = false,
                typedDialogueReply = ""
            )
        }
    }

    fun closeUnit() {
        ttsManager.stop()
        speechRecognizer.resetState()
        _uiState.update { it.copy(activeUnit = null) }
    }

    fun unlockAllUnitsForPreview() {
        sessionManager.unlockAllUnits(_uiState.value.activeLanguage)
    }

    fun selectStage(stage: UnitLessonStage) {
        speechRecognizer.resetState()
        _uiState.update { it.copy(stage = stage, speechError = null) }
        if (stage == UnitLessonStage.EAR_AND_SPEAK) {
            val phrase = _uiState.value.currentDrillPhrase
            if (phrase != null) {
                // Ear-Before-Eye: play slow audio automatically with text hidden
                ttsManager.speak(phrase.targetText, slow = true)
            }
        } else if (stage == UnitLessonStage.DIALOGUE) {
            val firstNpc = _uiState.value.dialogueMessages.firstOrNull()?.targetText
            if (firstNpc != null) {
                ttsManager.speak(firstNpc, slow = false)
            }
        }
    }

    fun speakText(text: String, slow: Boolean = false) {
        speechRecognizer.stopListening()
        ttsManager.speak(text, slow = slow)
    }

    fun toggleRevealText() {
        _uiState.update { it.copy(isTextRevealed = !it.isTextRevealed) }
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

    private fun handleEarAndSpeakSpeech(hypotheses: List<String>) {
        val state = _uiState.value
        val phrase = state.currentDrillPhrase ?: return
        val eval = PronunciationScorer.evaluate(
            target = phrase.targetText,
            spokenHypotheses = hypotheses,
            language = state.activeLanguage
        )
        val passed = eval.accuracyScore >= 60
        _uiState.update {
            it.copy(
                pronunciationResult = eval,
                isTextRevealed = true, // Reveal X-Ray & bridge after speaking!
                hasSpokenCurrentItem = it.hasSpokenCurrentItem || passed
            )
        }
        viewModelScope.launch {
            repository.recordAttempt(phrase.id, eval.accuracyScore, System.currentTimeMillis())
            val semantic = activeGoogleEngine.verifySpokenMeaning(
                spokenTargetText = eval.recognizedText,
                expectedGreek = phrase.greekTranslation,
                language = state.activeLanguage
            )
            _uiState.update { it.copy(semanticVerificationNote = semantic.explanationGreek) }
        }
    }

    fun nextDrillPhrase() {
        val list = _uiState.value.unitPhrases
        if (list.isEmpty()) return
        val nextIdx = _uiState.value.currentDrillIndex + 1
        if (nextIdx >= list.size) {
            // Advance automatically to Stage 3 (Spelling)
            selectStage(UnitLessonStage.SPELLING)
        } else {
            val nextPhrase = list[nextIdx]
            speechRecognizer.resetState()
            _uiState.update {
                it.copy(
                    currentDrillIndex = nextIdx,
                    isTextRevealed = false,
                    hasSpokenCurrentItem = false,
                    pronunciationResult = null,
                    semanticVerificationNote = null,
                    speechError = null
                )
            }
            ttsManager.speak(nextPhrase.targetText, slow = true)
        }
    }

    // --- Stage 3: Spelling ---
    fun toggleSpellingInputMode() {
        _uiState.update {
            it.copy(
                useKeyboardSpelling = !it.useKeyboardSpelling,
                selectedTiles = emptyList(),
                typedSpelling = "",
                spellingEvaluation = null
            )
        }
    }

    fun tapTile(tile: UnitLetterTile) {
        if (_uiState.value.spellingEvaluation != null) return
        _uiState.update { st ->
            if (st.selectedTiles.any { it.id == tile.id }) st
            else st.copy(selectedTiles = st.selectedTiles + tile)
        }
    }

    fun removeTile(tile: UnitLetterTile) {
        if (_uiState.value.spellingEvaluation != null) return
        _uiState.update { st ->
            st.copy(selectedTiles = st.selectedTiles.filterNot { it.id == tile.id })
        }
    }

    fun updateTypedSpelling(text: String) {
        _uiState.update { it.copy(typedSpelling = text, spellingEvaluation = null) }
    }

    fun appendAccent(ch: String) {
        _uiState.update { it.copy(typedSpelling = it.typedSpelling + ch, spellingEvaluation = null) }
    }

    fun clearSpelling() {
        _uiState.update { it.copy(selectedTiles = emptyList(), typedSpelling = "", spellingEvaluation = null) }
    }

    fun checkSpelling() {
        val st = _uiState.value
        val expected = st.currentSpellingWord?.word ?: return
        val attempt = if (st.useKeyboardSpelling) st.typedSpelling else st.selectedTiles.map { it.char }.joinToString("")
        val eval = SpellingChecker.check(expected, attempt)
        _uiState.update { it.copy(spellingEvaluation = eval) }
    }

    fun nextSpellingWord() {
        val words = _uiState.value.unitWords
        if (words.isEmpty()) return
        val nextIdx = (_uiState.value.spellingIndex + 1) % words.size
        val nextWord = words[nextIdx]
        val tiles = nextWord.word.mapIndexed { i, c -> UnitLetterTile(i, c) }.shuffled()
        _uiState.update {
            it.copy(
                spellingIndex = nextIdx,
                scrambledTiles = tiles,
                selectedTiles = emptyList(),
                typedSpelling = "",
                spellingEvaluation = null
            )
        }
        ttsManager.speak(nextWord.word, slow = false)
    }

    // --- Stage 4: Unit Spoken Dialogue with ML Kit Semantic Verification ---
    fun toggleDialogueHint() {
        _uiState.update { it.copy(showDialogueHint = !it.showDialogueHint) }
    }

    fun updateTypedDialogueReply(text: String) {
        _uiState.update { it.copy(typedDialogueReply = text) }
    }

    fun submitTypedDialogueReply() {
        val txt = _uiState.value.typedDialogueReply.trim()
        if (txt.isBlank()) return
        _uiState.update { it.copy(typedDialogueReply = "") }
        handleDialogueSpeech(listOf(txt))
    }

    private fun handleDialogueSpeech(hypotheses: List<String>) {
        val state = _uiState.value
        val unit = state.activeUnit ?: return
        val scenario = unit.dialogueScenario
        val turn = scenario.turns.getOrNull(state.dialogueTurnIndex) ?: return

        val candidates = listOf(turn.expectedUserTarget) + turn.alternativeAcceptedPhrases
        val bestEval = candidates
            .map { PronunciationScorer.evaluate(it, hypotheses, state.activeLanguage) }
            .maxByOrNull { it.accuracyScore } ?: return

        viewModelScope.launch {
            val semantic = activeGoogleEngine.verifySpokenMeaning(
                spokenTargetText = bestEval.recognizedText,
                expectedGreek = turn.userPromptGreek,
                language = state.activeLanguage
            )
            val passed = bestEval.accuracyScore >= 60 || semantic.isMeaningEquivalent
            val feedbackNote = if (semantic.isMeaningEquivalent && bestEval.accuracyScore < 60) {
                "Εναλλακτική έκφραση δεκτή μέσω Google ML Kit! (${semantic.backTranslatedGreek})"
            } else {
                bestEval.feedbackMessage
            }

            val userMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = true,
                targetText = bestEval.recognizedText.ifBlank { "…" },
                translationOrFeedback = feedbackNote,
                score = bestEval.accuracyScore
            )
            val updatedMsgs = state.dialogueMessages + userMsg

            if (passed) {
                val nextTurnIdx = state.dialogueTurnIndex + 1
                val nextTurn = scenario.turns.getOrNull(nextTurnIdx)
                if (nextTurn != null) {
                    val npcMsg = ChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        targetText = nextTurn.npcTargetText,
                        translationOrFeedback = nextTurn.npcGreekTranslation
                    )
                    _uiState.update {
                        it.copy(
                            dialogueTurnIndex = nextTurnIdx,
                            dialogueMessages = updatedMsgs + npcMsg,
                            speechError = null
                        )
                    }
                    delay(400)
                    ttsManager.speak(nextTurn.npcTargetText, slow = false)
                } else {
                    sessionManager.completeUnit(state.activeLanguage, unit.unitNumber)
                    _uiState.update {
                        it.copy(
                            dialogueMessages = updatedMsgs,
                            dialogueCompleted = true,
                            maxUnlockedUnit = sessionManager.maxUnlockedUnit(state.activeLanguage),
                            speechError = null
                        )
                    }
                }
            } else {
                _uiState.update {
                    it.copy(
                        dialogueMessages = updatedMsgs,
                        speechError = "Δοκίμασε ξανά δυνατά στο μικρόφωνο (χρειάζεται >= 60% ή σωστό νόημα)."
                    )
                }
            }
        }
    }
}
