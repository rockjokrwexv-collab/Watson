package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.model.AssistantLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

private const val TAG = "VoiceController"

class VoiceController(
    private val context: Context,
    private val mainScope: CoroutineScope,
    private val onPartialTranscript: (String) -> Unit,
    private val onFinalTranscript: (String) -> Unit,
    onRmsChanged: (Float) -> Unit,
    private val onListeningStopped: () -> Unit,
    private val onSpeechError: (String, Boolean) -> Unit,
    private val onSpeakingStateChanged: (Boolean) -> Unit,
    private val onSpeechCompletedNaturally: () -> Unit
) {

    private val emitRmsChanged: (Float) -> Unit = onRmsChanged

    val isSpeechRecognitionAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(context)

    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false
    private var currentLocale: Locale = Locale.US
    private var listeningSessionId = 0L
    private var activeUtteranceId: String? = null

    init {
        initTts()
    }

    private fun initTts() {
        try {
            textToSpeech = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    applyLocaleToTts(currentLocale)
                    textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            mainScope.launch(Dispatchers.Main) {
                                if (utteranceId == activeUtteranceId) {
                                    onSpeakingStateChanged(true)
                                }
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            mainScope.launch(Dispatchers.Main) {
                                if (utteranceId == activeUtteranceId) {
                                    activeUtteranceId = null
                                    onSpeakingStateChanged(false)
                                    onSpeechCompletedNaturally()
                                }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainScope.launch(Dispatchers.Main) {
                                if (utteranceId == activeUtteranceId) {
                                    activeUtteranceId = null
                                    onSpeakingStateChanged(false)
                                    onSpeechCompletedNaturally()
                                }
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            mainScope.launch(Dispatchers.Main) {
                                if (utteranceId == activeUtteranceId) {
                                    activeUtteranceId = null
                                    onSpeakingStateChanged(false)
                                    onSpeechCompletedNaturally()
                                }
                            }
                        }
                    })
                } else {
                    Log.w(TAG, "TextToSpeech init failed with status $status")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing TextToSpeech", e)
        }
    }

    fun setLanguage(language: AssistantLanguage) {
        currentLocale = Locale.forLanguageTag(language.localeTag)
        if (ttsReady) {
            applyLocaleToTts(currentLocale)
        }
    }

    private fun applyLocaleToTts(locale: Locale) {
        val result = textToSpeech?.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Log.w(TAG, "TTS locale $locale not installed; falling back to default")
            textToSpeech?.language = Locale.getDefault()
        }
    }

    fun startListening(language: AssistantLanguage) {
        if (!isSpeechRecognitionAvailable) {
            onSpeechError("Voice recognition service is unavailable on this device. Type your question below.", false)
            return
        }

        stopSpeaking()
        destroyRecognizer()
        val sessionId = ++listeningSessionId

        try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = Unit

                override fun onBeginningOfSpeech() = Unit

                override fun onRmsChanged(rmsdB: Float) {
                    if (sessionId == listeningSessionId) {
                        emitRmsChanged(rmsdB)
                    }
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() = Unit

                override fun onError(error: Int) {
                    if (sessionId != listeningSessionId) return
                    val isSilenceTimeout = error == SpeechRecognizer.ERROR_NO_MATCH ||
                        error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT
                    val message = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            "Speech service network error."
                        SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that. Tap the orb and try again."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Tap the orb to speak."
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy. Try again."
                        else -> "Voice input stopped (code $error)."
                    }
                    destroyRecognizer()
                    onListeningStopped()
                    onSpeechError(message, isSilenceTimeout)
                }

                override fun onResults(results: Bundle?) {
                    if (sessionId != listeningSessionId) return
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val spoken = matches?.firstOrNull()?.trim().orEmpty()
                    destroyRecognizer()
                    onListeningStopped()
                    if (spoken.isNotBlank()) {
                        onFinalTranscript(spoken)
                    } else {
                        onSpeechError("No speech recognized. Please try again.", true)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    if (sessionId != listeningSessionId) return
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                        .orEmpty()
                    if (partial.isNotBlank()) {
                        onPartialTranscript(partial)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.localeTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }

            speechRecognizer = recognizer
            recognizer.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start SpeechRecognizer", e)
            onListeningStopped()
            onSpeechError("Could not start voice recognition: ${e.localizedMessage ?: "unknown error"}", false)
        }
    }

    fun stopListening() {
        listeningSessionId++
        try {
            speechRecognizer?.cancel()
        } catch (e: Exception) {
            Log.w(TAG, "Error cancelling SpeechRecognizer", e)
        }
        destroyRecognizer()
        onListeningStopped()
    }

    fun speak(text: String): Boolean {
        if (!ttsReady || text.isBlank()) return false
        return try {
            val utteranceId = UUID.randomUUID().toString()
            activeUtteranceId = utteranceId
            val result = textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            if (result == TextToSpeech.SUCCESS) {
                true
            } else {
                activeUtteranceId = null
                onSpeakingStateChanged(false)
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error speaking TTS", e)
            activeUtteranceId = null
            onSpeakingStateChanged(false)
            false
        }
    }

    fun stopSpeaking() {
        activeUtteranceId = null
        try {
            textToSpeech?.stop()
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping TTS", e)
        }
        onSpeakingStateChanged(false)
    }

    private fun destroyRecognizer() {
        try {
            speechRecognizer?.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "Error destroying SpeechRecognizer", e)
        }
        speechRecognizer = null
    }

    fun release() {
        listeningSessionId++
        destroyRecognizer()
        activeUtteranceId = null
        try {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
        } catch (e: Exception) {
            Log.w(TAG, "Error shutting down TTS", e)
        }
        textToSpeech = null
    }
}
