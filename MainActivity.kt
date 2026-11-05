package com.hunterai.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private lateinit var heard: TextView
    private lateinit var reply: TextView
    private lateinit var tts: TextToSpeech
    private var speechRecognizer: SpeechRecognizer? = null
    private val requestAudio = 41

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), requestAudio)
        }
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 40, 28, 32)
            setBackgroundColor(Color.rgb(5, 10, 22))
        }

        val title = TextView(this).apply {
            text = "H U N T E R"
            textSize = 30f
            setTextColor(Color.rgb(75, 190, 255))
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "PERSONAL AI ASSISTANT"
            textSize = 12f
            letterSpacing = 0.22f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "SYSTEM ONLINE"
            textSize = 13f
            setTextColor(Color.rgb(90, 235, 190))
            gravity = Gravity.CENTER
            setPadding(0, 34, 0, 24)
        }
        val orb = TextView(this).apply {
            text = "◉"
            textSize = 92f
            setTextColor(Color.rgb(55, 170, 255))
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 18)
        }
        heard = TextView(this).apply {
            text = "Tap the microphone and say a command"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 12)
        }
        reply = TextView(this).apply {
            text = "Hello! I am Hunter. How can I help you?"
            textSize = 15f
            setTextColor(Color.rgb(190, 215, 240))
            gravity = Gravity.CENTER
            setPadding(12, 16, 12, 24)
        }
        val mic = Button(this).apply {
            text = "🎙  TALK TO HUNTER"
            textSize = 16f
            setOnClickListener { startListening() }
        }
        val help = TextView(this).apply {
            text = "Telugu + English  •  Male voice  •  Version 1.0"
            textSize = 11f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, 28, 0, 0)
        }

        page.addView(title, matchWrap())
        page.addView(subtitle, matchWrap())
        page.addView(status, matchWrap())
        page.addView(orb, matchWrap())
        page.addView(heard, matchWrap())
        page.addView(reply, matchWrap())
        page.addView(mic, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 58))
        page.addView(help, matchWrap())
        setContentView(page)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            say("Speech recognition is not available on this phone.")
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), requestAudio)
            return
        }
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer?.setRecognitionListener(object : android.speech.RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                status.text = "LISTENING..."
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { status.text = "THINKING..." }
            override fun onError(error: Int) {
                status.text = "READY"
                reply.text = "I couldn't hear that. Please try again."
            }
            override fun onResults(results: Bundle?) {
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull().orEmpty()
                heard.text = "You: $spoken"
                handleCommand(spoken)
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "te-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "te-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Talk to Hunter")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        try {
            speechRecognizer?.startListening(intent)
        } catch (_: Exception) {
            status.text = "READY"
            Toast.makeText(this, "Speech recognition could not start", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleCommand(input: String) {
        val q = input.lowercase(Locale.ROOT)
        val answer = when {
            q.contains("time") || q.contains("సమయం") ->
                "The time is " + SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
            q.contains("hello") || q.contains("హలో") || q.contains("హాయ్") ->
                "Hello bro! Hunter is ready. ఎలా help చేయాలి?"
            q.contains("settings") || q.contains("సెట్టింగ్స్") -> {
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                "Opening phone settings."
            }
            q.contains("battery") || q.contains("బ్యాటరీ") -> {
                val battery = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val level = battery?.getIntExtra("level", -1) ?: -1
                "Your battery level is $level percent."
            }
            else ->
                "I heard you. Full AI chat will be connected in the next version. ఇప్పటికి basic commands మాత్రమే పనిచేస్తాయి."
        }
        say(answer)
    }

    private fun say(message: String) {
        reply.text = message
        status.text = "HUNTER RESPONDING"
        if (::tts.isInitialized) {
            val result = tts.setLanguage(Locale("en", "IN"))
            tts.setSpeechRate(0.92f)
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "hunter_reply")
        }
        status.postDelayed({ status.text = "SYSTEM ONLINE" }, 2500)
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            tts.language = Locale("en", "IN")
            tts.setSpeechRate(0.92f)
        }
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }
}
