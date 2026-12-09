package com.falalingua.app.data.speech

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.domain.model.TargetLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class VoiceOption(
    val id: String,
    val displayName: String,
    val isOffline: Boolean
)

@Singleton
class MultiLanguageTtsManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sessionManager: LanguageSessionManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private var tts: TextToSpeech? = null
    private var currentVoicesMap: Map<String, Voice> = emptyMap()
    private var focusRequest: AudioFocusRequest? = null

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isActiveVoiceMissing = MutableStateFlow(false)
    val isActiveVoiceMissing: StateFlow<Boolean> = _isActiveVoiceMissing.asStateFlow()

    private val _availableVoices = MutableStateFlow<List<VoiceOption>>(emptyList())
    val availableVoices: StateFlow<List<VoiceOption>> = _availableVoices.asStateFlow()

    private val _selectedVoiceId = MutableStateFlow<String?>(null)
    val selectedVoiceId: StateFlow<String?> = _selectedVoiceId.asStateFlow()

    init {
        // Exact v5.0 system TextToSpeech initialization confirmed working on device
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                setupProgressListener()
                applyLanguage(sessionManager.selectedLanguage.value)
                _isReady.value = true
            } else {
                _isReady.value = false
            }
        }

        scope.launch {
            sessionManager.selectedLanguage.collect { language ->
                if (_isReady.value) {
                    applyLanguage(language)
                }
            }
        }
    }

    private fun setupProgressListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
            }

            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
                releaseSpeakerFocus()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
                releaseSpeakerFocus()
            }
        })
    }

    private fun requestSpeakerFocus() {
        val am = audioManager ?: return
        runCatching {
            am.mode = AudioManager.MODE_NORMAL
            am.isSpeakerphoneOn = true
            val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val currentVol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (currentVol < (maxVol * 0.75f).toInt()) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, maxVol, 0)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(attrs)
                    .build()
                focusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            }
        }
    }

    private fun releaseSpeakerFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(null)
            }
        }
    }

    private fun applyLanguage(language: TargetLanguage) {
        val engine = tts ?: return
        val locale = language.toLocale()
        val availability = engine.isLanguageAvailable(locale)

        if (availability == TextToSpeech.LANG_MISSING_DATA ||
            availability == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            _isActiveVoiceMissing.value = true
            engine.language = Locale(locale.language)
        } else {
            _isActiveVoiceMissing.value = false
            engine.language = locale
        }

        val allEngineVoices = runCatching { engine.voices.orEmpty() }.getOrDefault(emptySet())
        val matchingVoices = allEngineVoices.filter { voice ->
            voice.locale.language.equals(locale.language, ignoreCase = true)
        }.sortedByDescending { voice ->
            voice.locale.country.equals(locale.country, ignoreCase = true)
        }.sortedBy { it.isNetworkConnectionRequired }

        val voicesToShow = if (matchingVoices.isNotEmpty()) matchingVoices else allEngineVoices.toList().take(8)

        currentVoicesMap = voicesToShow.associateBy { it.name }
        _availableVoices.value = voicesToShow.mapIndexed { idx, voice ->
            val tag = voice.locale.toLanguageTag().ifBlank { language.bcp47Tag }
            val modeLabel = if (voice.isNetworkConnectionRequired) "Online" else "Offline"
            VoiceOption(
                id = voice.name,
                displayName = "Φωνή $tag #${idx + 1} ($modeLabel)",
                isOffline = !voice.isNetworkConnectionRequired
            )
        }
        val defaultVoice = matchingVoices.firstOrNull()
        if (defaultVoice != null) {
            engine.voice = defaultVoice
            _selectedVoiceId.value = defaultVoice.name
        } else {
            _selectedVoiceId.value = engine.voice?.name
        }
    }

    fun selectVoice(voiceId: String) {
        val voice = currentVoicesMap[voiceId] ?: return
        tts?.voice = voice
        _selectedVoiceId.value = voiceId
    }

    fun speak(text: String, slow: Boolean = false) {
        speakWithRate(text, if (slow) 0.72f else 0.98f)
    }

    fun speakWithRate(text: String, speechRate: Float) {
        val engine = tts ?: return
        if (!_isReady.value) return

        requestSpeakerFocus()
        engine.stop()
        engine.setSpeechRate(speechRate.coerceIn(0.55f, 1.35f))
        engine.setPitch(1.0f)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, UUID.randomUUID().toString())
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
        releaseSpeakerFocus()
    }

    fun openTtsInstallSettings() {
        val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(installIntent)
        }
    }
}
