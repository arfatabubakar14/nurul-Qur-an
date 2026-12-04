package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

/**
 * Optional device-provided Arabic speech recognition bridge used for live word-spotting
 * while the learner recites.
 *
 * Privacy & Hardware Notes:
 * - Only activated when the learner explicitly enables live word-alignment and consents.
 * - Availability depends on the device's installed speech recognition service; if unavailable
 *   or unable to share the microphone concurrently with AudioRecord, continuous local recording
 *   still proceeds without interruption.
 */
class DeviceSpeechRecognitionBridge(private val context: Context) {

    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening = false

    fun isAvailableOnDevice(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    fun startListening(
        preferOffline: Boolean,
        onPartialResult: (transcript: String, confidence: Float) -> Unit,
        onStatusError: (String) -> Unit
    ): Boolean {
        if (!isAvailableOnDevice()) {
            onStatusError("System speech recognition service is unavailable on this device.")
            return false
        }

        stopListening()
        return try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    // Restart listening gently while session stays active
                    if (isListening) {
                        restartRecognitionIntent(recognizer, preferOffline)
                    }
                }

                override fun onError(error: Int) {
                    if (!isListening) return
                    when (error) {
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT,
                        SpeechRecognizer.ERROR_NO_MATCH -> {
                            restartRecognitionIntent(recognizer, preferOffline)
                        }
                        SpeechRecognizer.ERROR_AUDIO,
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> {
                            isListening = false
                            onStatusError("Microphone could not be shared with system speech recognizer; local WAV recording continues.")
                        }
                        SpeechRecognizer.ERROR_NETWORK,
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> {
                            isListening = false
                            onStatusError("Device speech service requires network access (no offline Arabic speech pack installed).")
                        }
                        else -> {
                            isListening = false
                            onStatusError("Device speech recognizer paused (code $error); local recording continues.")
                        }
                    }
                }

                override fun onResults(results: Bundle?) {
                    emitBundle(results, defaultConfidence = 0.86f, onPartialResult)
                    if (isListening) {
                        restartRecognitionIntent(recognizer, preferOffline)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    emitBundle(partialResults, defaultConfidence = 0.82f, onPartialResult)
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            speechRecognizer = recognizer
            isListening = true
            restartRecognitionIntent(recognizer, preferOffline)
            true
        } catch (e: Exception) {
            isListening = false
            onStatusError(e.localizedMessage ?: "Unable to start device speech recognizer.")
            false
        }
    }

    fun stopListening() {
        isListening = false
        speechRecognizer?.let { recognizer ->
            try {
                recognizer.stopListening()
                recognizer.cancel()
                recognizer.destroy()
            } catch (_: Exception) {
            }
        }
        speechRecognizer = null
    }

    private fun restartRecognitionIntent(recognizer: SpeechRecognizer, preferOffline: Boolean) {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, preferOffline)
        }
        recognizer.startListening(intent)
    }

    private fun emitBundle(
        bundle: Bundle?,
        defaultConfidence: Float,
        onPartialResult: (String, Float) -> Unit
    ) {
        val matches = bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        val transcript = matches?.firstOrNull()?.trim().orEmpty()
        if (transcript.isBlank()) return

        val scores = bundle?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)
        val confidence = scores?.firstOrNull()?.takeIf { it in 0f..1f } ?: defaultConfidence
        onPartialResult(transcript, confidence)
    }
}
