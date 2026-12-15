package com.skaiagent

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.graphics.Color
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var conversation: TextView
    private lateinit var input: EditText
    private var tts: TextToSpeech? = null
    private val blue = Color.rgb(25, 105, 210)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22, 28, 22, 18); setBackgroundColor(Color.rgb(245, 249, 255)) }
        val header = TextView(this).apply { text = "SK AI Agent"; textSize = 27f; setTextColor(blue); gravity = Gravity.CENTER; setPadding(8, 16, 8, 4) }
        val status = TextView(this).apply { text = "● READY  |  Your personal assistant"; textSize = 13f; setTextColor(Color.rgb(70, 130, 90)); gravity = Gravity.CENTER; setPadding(8, 4, 8, 18) }
        conversation = TextView(this).apply { text = "SK AI Agent: Assalam-o-alaikum! Main aapka assistant hoon. Aap message type karein ya mic dabayein.\n\nNote: AI cloud connection abhi configure nahi hai; filhaal app basic local demo mode mein hai."; textSize = 16f; setTextColor(Color.rgb(35, 45, 60)); setPadding(16, 18, 16, 18) }
        val scroll = ScrollView(this).apply { addView(conversation) }
        root.addView(header)
        root.addView(status)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        input = EditText(this).apply { hint = "Yahan apna message likhein..."; textSize = 16f; setSingleLine(false); minLines = 2; setPadding(14, 10, 14, 10); setBackgroundColor(Color.WHITE) }
        root.addView(input, LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(0, 12, 0, 0) }
        val mic = Button(this).apply { text = "🎙 Voice"; setOnClickListener { startVoiceInput() } }
        val send = Button(this).apply { text = "Send"; setTextColor(Color.WHITE); setBackgroundColor(blue); setOnClickListener { sendMessage() } }
        actions.addView(mic, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        actions.addView(send, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(actions)
        setContentView(root)
    }

    private fun sendMessage() {
        val message = input.text.toString().trim()
        if (message.isEmpty()) return
        conversation.append("\n\nYou: $message\nSK AI Agent: Main ne aapka message receive kar liya. Real AI jawab ke liye secure AI API/backend connect karna baqi hai.")
        input.text.clear()
    }

    private fun startVoiceInput() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Bol kar message dein")
            }
            startActivityForResult(intent, 101)
        } catch (_: Exception) {
            conversation.append("\n\nSK AI Agent: Is device par voice recognition available nahi hai.")
        }
    }

    @Deprecated("Deprecated by Android; kept for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101 && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) { input.setText(spoken); input.setSelection(spoken.length) }
        }
    }

    override fun onInit(status: Int) { if (status == TextToSpeech.SUCCESS) tts?.language = Locale("ur", "PK") }
    override fun onDestroy() { tts?.stop(); tts?.shutdown(); super.onDestroy() }
}
