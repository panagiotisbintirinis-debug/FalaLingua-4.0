package com.falalingua.app.data.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed interface SpeechRecognitionState {
    data object Idle : SpeechRecognitionState
    data class Listening(val partialText: String = "", val rmsDb: Float = 0f) : SpeechRecognitionState
    data class Success(val hypotheses: List<String>) : SpeechRecognitionState
    data class Error(val message: String) : SpeechRecognitionState
}

@Singleton
class MultiLanguageSpeechRecognizer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var speechRecognizer: SpeechRecognizer? = null

    private val _state = MutableStateFlow<SpeechRecognitionState>(SpeechRecognitionState.Idle)
    val state: StateFlow<SpeechRecognitionState> = _state.asStateFlow()

    fun startListening(languageTag: String) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _state.value = SpeechRecognitionState.Error(
                "Η αναγνώριση ομιλίας δεν είναι διαθέσιμη σε αυτή τη συσκευή. Μπορείς να χρησιμοποιήσεις τη γραπτή εξάσκηση."
            )
            return
        }

        destroyRecognizer()

        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _state.value = SpeechRecognitionState.Listening()
            }

            override fun onBeginningOfSpeech() = Unit

            override fun onRmsChanged(rmsdB: Float) {
                val current = _state.value
                if (current is SpeechRecognitionState.Listening) {
                    _state.value = current.copy(rmsDb = rmsdB.coerceAtLeast(0f))
                }
            }

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() = Unit

            override fun onError(error: Int) {
                val errorMessage = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "Δεν αναγνωρίστηκαν λέξεις. Δοκίμασε ξανά."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Δεν ανιχνεύθηκε φωνή."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Λείπει η άδεια μικροφώνου."
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Πρόβλημα σύνδεσης για την αναγνώριση ομιλίας."
                    else -> "Σφάλμα μικροφώνου ($error). Προσπάθησε ξανά ή γράψε την απάντηση."
                }
                _state.value = SpeechRecognitionState.Error(errorMessage)
                destroyRecognizer()
            }

            override fun onResults(results: Bundle?) {
                val matches = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.toList()
                    .orEmpty()
                _state.value = SpeechRecognitionState.Success(matches)
                destroyRecognizer()
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                val current = _state.value
                if (current is SpeechRecognitionState.Listening && partial.isNotBlank()) {
                    _state.value = current.copy(partialText = partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        }

        _state.value = SpeechRecognitionState.Listening()
        recognizer.startListening(intent)
    }

    fun stopListening() {
        runCatching { speechRecognizer?.stopListening() }
    }

    fun resetState() {
        destroyRecognizer()
        _state.value = SpeechRecognitionState.Idle
    }

    fun destroyRecognizer() {
        runCatching {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
    }
}
