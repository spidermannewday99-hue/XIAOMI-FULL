package hu.xiaomifull.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private lateinit var status: TextView
    private lateinit var transcript: TextView
    private lateinit var listenButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Ezen a készüléken nem érhető el beszédfelismerő szolgáltatás."
        }
        requestAudioPermission()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 48, 28, 28)
            setBackgroundColor(0xFF101522.toInt())
        }

        val title = TextView(this).apply {
            text = "XIAOMI FULL"
            textSize = 30f
            setTextColor(0xFF66D9FF.toInt())
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Magyar hangasszisztens – indulásra kész"
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 24)
        }
        listenButton = Button(this).apply {
            text = "BESZÉLJÜNK"
            textSize = 18f
            setOnClickListener { startListening() }
        }
        transcript = TextView(this).apply {
            text = "Itt jelenik meg, amit mondasz."
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 28, 0, 0)
        }

        root.addView(title)
        root.addView(status)
        root.addView(listenButton)
        root.addView(transcript)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun requestAudioPermission() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 100)
        }
    }

    private fun startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestAudioPermission()
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Nincs elérhető beszédfelismerő."
            return
        }

        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer?.setRecognitionListener(object : android.speech.RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { status.text = "Figyelek..." }
            override fun onBeginningOfSpeech() { status.text = "Hallom a hangodat." }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { status.text = "Feldolgozás..." }
            override fun onError(error: Int) {
                status.text = "Nem sikerült felismerni. Próbáld újra."
                listenButton.isEnabled = true
            }
            override fun onResults(results: Bundle?) {
                val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull().orEmpty()
                transcript.text = "Te: $words"
                respond(words)
                listenButton.isEnabled = true
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hu-HU")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hu-HU")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Mondd, miben segíthetek?")
        }
        listenButton.isEnabled = false
        speechRecognizer?.startListening(intent)
    }

    private fun respond(input: String) {
        val answer = when {
            input.isBlank() -> "Nem értettem. Kérlek, mondd el újra."
            input.contains("szia", ignoreCase = true) ->
                "Szia! Itt vagyok. Miben segíthetek?"
            input.contains("neved", ignoreCase = true) ->
                "A nevem XIAOMI."
            input.contains("mennyi az idő", ignoreCase = true) ->
                "A telefonod órája szerint most ${java.text.SimpleDateFormat("H óra m perc", Locale("hu", "HU")).format(java.util.Date())} van."
            else ->
                "Hallottam, hogy ezt mondtad: $input. Ez az első verzió. A következő fejlesztésben bekötjük a mesterséges intelligenciát és a telefonos műveleteket."
        }
        transcript.append("\n\nXIAOMI: $answer")
        tts?.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "xiaomi_reply")
        status.text = "Kész. Újra beszélhetsz."
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            tts?.language = Locale("hu", "HU")
        }
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
