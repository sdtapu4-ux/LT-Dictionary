package com.example.core.audio

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class AccentVoice(val label: String, val locale: Locale) {
    US_ENGLISH("US English", Locale.US),
    UK_ENGLISH("UK English", Locale.UK),
    BANGLA("বাংলা (Bangla)", Locale.forLanguageTag("bn-BD"))
}

class SpeechManager(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var initialized = false

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        try {
            tts = TextToSpeech(appContext, this)
        } catch (e: Exception) {
            Log.e("SpeechManager", "TextToSpeech init failed", e)
            _statusMessage.value = "Text-to-Speech unavailable on this device."
        }
    }

    override fun onInit(status: Int) {
        initialized = status == TextToSpeech.SUCCESS
        if (!initialized) {
            _statusMessage.value = "Voice engine could not initialize; visual phonetics remain active."
        }
    }

    fun speak(
        text: String,
        accent: AccentVoice = AccentVoice.US_ENGLISH,
        speed: Float = 1.0f,
        audioUrl: String? = null
    ) {
        if (text.isBlank()) return
        _statusMessage.value = null

        if (!audioUrl.isNullOrBlank() && accent != AccentVoice.BANGLA) {
            try {
                mediaPlayer?.release()
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(audioUrl)
                    setOnPreparedListener {
                        _isSpeaking.value = true
                        start()
                    }
                    setOnCompletionListener {
                        _isSpeaking.value = false
                    }
                    setOnErrorListener { _, _, _ ->
                        _isSpeaking.value = false
                        speakWithTts(text, accent, speed)
                        true
                    }
                    prepareAsync()
                }
                return
            } catch (_: Exception) {
                // Fall back seamlessly to Android TTS
            }
        }
        speakWithTts(text, accent, speed)
    }

    private fun speakWithTts(text: String, accent: AccentVoice, speed: Float) {
        val engine = tts
        if (!initialized || engine == null) {
            _statusMessage.value = "Audio voice unavailable on this device. Refer to IPA/Bangla pronunciation."
            return
        }
        val langResult = engine.setLanguage(accent.locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (accent == AccentVoice.BANGLA) {
                val fallbackBn = engine.setLanguage(Locale.forLanguageTag("bn-IN"))
                if (fallbackBn == TextToSpeech.LANG_MISSING_DATA || fallbackBn == TextToSpeech.LANG_NOT_SUPPORTED) {
                    _statusMessage.value = "Bengali TTS voice pack is not installed on this device."
                    return
                }
            } else {
                engine.setLanguage(Locale.US)
            }
        }
        engine.setSpeechRate(speed.coerceIn(0.5f, 1.75f))
        _isSpeaking.value = true
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "lt_dict_${System.currentTimeMillis()}")
        _isSpeaking.value = false
    }

    fun stop() {
        try {
            tts?.stop()
            mediaPlayer?.stop()
        } catch (_: Exception) {
        } finally {
            _isSpeaking.value = false
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
    }
}
