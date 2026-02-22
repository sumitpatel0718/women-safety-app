package com.womensafety.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.util.Locale
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class VoiceAssistant(private val context: Context, private val onDangerDetected: () -> Unit, private val onListeningStatus: (Boolean, String) -> Unit) : RecognitionListener, TextToSpeech.OnInitListener {

    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var isListening = false
    private var selectedLangCode = "en-US"

    fun init(langCode: String) {
        selectedLangCode = langCode
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer?.setRecognitionListener(this)
        }
        textToSpeech = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = textToSpeech?.setLanguage(Locale.forLanguageTag(selectedLangCode))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Fallback to English
                textToSpeech?.setLanguage(Locale.US)
            }
        }
    }

    fun speak(text: String) {
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    fun startListening() {
        if (isListening) return
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, selectedLangCode)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        speechRecognizer?.startListening(intent)
        isListening = true
        onListeningStatus(true, "Listening...")
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        isListening = false
        onListeningStatus(false, "Tap mic to speak")
    }

    // RecognitionListener Methods
    override fun onReadyForSpeech(params: Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {
        isListening = false
        onListeningStatus(false, "Processing...")
    }

    override fun onError(error: Int) {
        isListening = false
        onListeningStatus(false, "Error occurred ($error). Tap mic to speak")
    }

    override fun onResults(results: Bundle?) {
        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        if (!matches.isNullOrEmpty()) {
            val spokenText = matches[0].lowercase()
            onListeningStatus(false, "You said: $spokenText")
            processText(spokenText)
        }
    }

    override fun onPartialResults(partialResults: Bundle?) {}
    override fun onEvent(eventType: Int, params: Bundle?) {}

    private fun processText(text: String) {
        val criticalKeywords = listOf("danger", "help", "bachao", "save me", "emergency", "डेंजर", "बचाओ", "मदद", "खतरा")
        var isDanger = false

        for (keyword in criticalKeywords) {
            if (text.contains(keyword)) {
                isDanger = true
                break
            }
        }

        if (isDanger) {
            speak("Emergency sequence initiated.")
            onDangerDetected()
        } else {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val generativeModel = GenerativeModel(
                        modelName = "gemini-3-flash-preview",
                        apiKey = "AIzaSyBnyEjA9s6pPFkjvbQXdPPNFuKcsoEJyT8"
                    )
                    val response = generativeModel.generateContent(
                        "You are a helpful women safety voice assistant. Keep your response short, conversational, and direct, suitable for voice output. Respond to this: $text"
                    )
                    val replyText = response.text ?: "I am here."
                    CoroutineScope(Dispatchers.Main).launch {
                        speak(replyText)
                    }
                } catch (e: Exception) {
                    CoroutineScope(Dispatchers.Main).launch {
                        speak("I could not generate a response, but I am still actively listening for danger.")
                    }
                }
            }
        }
    }

    fun destroy() {
        speechRecognizer?.destroy()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
    }
}
