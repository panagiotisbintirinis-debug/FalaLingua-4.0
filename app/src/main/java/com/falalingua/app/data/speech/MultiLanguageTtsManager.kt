package com.falalingua.app.data.speech

import android.content.Context
import android.content.Intent
import android.media.AudioManager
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

    private val _autoBoostVolume = MutableStateFlow(true)
    val autoBoostVolume: StateFlow<Boolean> = _autoBoostVolume.asStateFlow()

    init {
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
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
            }
        })
    }

    fun setAutoBoostVolume(enabled: Boolean) {
        _autoBoostVolume.value = enabled
        if (enabled) {
            ensureMediaVolume(forceMax = false)
        }
    }

    fun boostVolumeToMaxNow() {
        val am = audioManager ?: return
        runCatching {
            val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, maxVol, AudioManager.FLAG_SHOW_UI)
        }
    }

    private fun ensureMediaVolume(forceMax: Boolean = false) {
        if (!_autoBoostVolume.value && !forceMax) return
        val am = audioManager ?: return
        runCatching {
            val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val curVol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            val target = if (forceMax) maxVol else (maxVol * 0.90f).toInt().coerceAtLeast(1)
            if (curVol < target) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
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

        val allVoices = runCatching { engine.voices.orEmpty() }.getOrDefault(emptySet())
        val matchingVoices = allVoices.filter { voice ->
            voice.locale.language.equals(locale.language, ignoreCase = true)
        }.sortedByDescending { voice ->
            voice.locale.country.equals(locale.country, ignoreCase = true)
        }.sortedBy { it.isNetworkConnectionRequired }

        val voicesToShow = if (matchingVoices.isNotEmpty()) matchingVoices else allVoices.toList().take(8)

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

        ensureMediaVolume(forceMax = false)
        engine.stop()
        engine.setSpeechRate(speechRate.coerceIn(0.55f, 1.35f))
        engine.setPitch(1.0f)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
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
