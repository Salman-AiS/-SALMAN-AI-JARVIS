
package com.salmanai.jarvis

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.*
import android.graphics.Color
import android.view.Gravity
import java.util.Locale
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread
class MainActivity : Activity() {

    private val BACKEND_URL = "https://script.google.com/macros/s/AKfycbz8pelqo0Qn9f-tLRqLh7v1ULxuOhXMTO-XY2AyTmGZMeZPlx9TVTQXku16IlHlSPxK/exec"

    private var speaker: TextToSpeech? = null

    private var speaker: TextToSpeech? = null
    private lateinit var input: EditText
    private lateinit var chat: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        speaker = TextToSpeech(this) {
            if (it == TextToSpeech.SUCCESS) {
                speaker?.language = Locale.US
            }
        }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(24, 35, 24, 24)
        layout.setBackgroundColor(Color.rgb(5, 12, 25))

        val title = TextView(this)
        title.text = "SALMAN AI"
        title.textSize = 32f
        title.setTextColor(Color.CYAN)
        title.gravity = Gravity.CENTER

        val status = TextView(this)
        status.text = "YOUR PERSONAL AI ASSISTANT"
        status.setTextColor(Color.WHITE)
        status.gravity = Gravity.CENTER

        chat = TextView(this)
        chat.text = "Salman: Assalamualaikum! I am ready."
        chat.textSize = 17f
        chat.setTextColor(Color.GREEN)
        chat.setPadding(10, 30, 10, 30)

        input = EditText(this)
        input.hint = "Message Salman..."
        input.setTextColor(Color.WHITE)
        input.setHintTextColor(Color.GRAY)

        val send = Button(this)
        send.text = "SEND MESSAGE"

        val voice = Button(this)
        voice.text = "TALK TO SALMAN"

        send.setOnClickListener {
    val message = input.text.toString().trim()

    if (message.isNotEmpty()) {
        chat.text = "You: $message\n\nSalman: Thinking..."
        input.text.clear()
        sendToGemini(message)
    }
        }
            }
        }

        voice.setOnClickListener {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            try {
                startActivityForResult(intent, 100)
            } catch (e: Exception) {
                Toast.makeText(this, "Voice unavailable", Toast.LENGTH_SHORT).show()
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(chat)
        layout.addView(input)
        layout.addView(send)
        layout.addView(voice)

        setContentView(layout)
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
            
private fun sendToGemini(message: String) {
    thread {
        try {
            val url = URL(BACKEND_URL)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.connectTimeout = 30000
            connection.readTimeout = 60000
            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            val json = JSONObject()
json.put("message", message)

            connection.outputStream.use {
                it.write(json.toString().toByteArray(Charsets.UTF_8))
            }

            val result = connection.inputStream.bufferedReader().use {
                it.readText()
            }

            val reply = JSONObject(result)
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            runOnUiThread {
                chat.text = "You: $message\n\nSalman: $reply"
                speaker?.speak(
                    reply,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "salman_reply"
                )
            }

            connection.disconnect()

        } catch (e: Exception) {
            runOnUiThread {
                chat.text = "Salman: Connection error: ${e.message}"
            }
        }
    }
}

    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val result = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )
            val message = result?.firstOrNull() ?: ""

            input.setText(message)
            chat.text = "You: $message"
        }
    }

    override fun onDestroy() {
        speaker?.stop()
        speaker?.shutdown()
        super.onDestroy()
    }
}
