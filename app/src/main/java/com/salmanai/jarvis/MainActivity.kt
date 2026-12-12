
package com.salmanai.jarvis

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.concurrent.thread

class MainActivity : Activity() {

    private val BACKEND_URL =
        "https://script.google.com/macros/s/AKfycbz8pelqo0Qn9f-tLRqLh7v1ULxuOhXMTO-XY2AyTmGZMeZPlx9TVTQXku16IlHlSPxK/exec"

    private var speaker: TextToSpeech? = null

    private lateinit var input: EditText
    private lateinit var chat: TextView
    private lateinit var sendButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        speaker = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                speaker?.language = Locale.US
            }
        }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(20, 25, 20, 20)
        layout.setBackgroundColor(Color.rgb(5, 12, 25))

        val title = TextView(this)
        title.text = "SALMAN AI"
        title.textSize = 32f
        title.setTextColor(Color.CYAN)
        title.gravity = Gravity.CENTER
        title.setPadding(0, 15, 0, 5)

        val status = TextView(this)
        status.text = "YOUR PERSONAL AI ASSISTANT"
        status.textSize = 13f
        status.setTextColor(Color.WHITE)
        status.gravity = Gravity.CENTER
        status.setPadding(0, 0, 0, 20)

        chat = TextView(this)
        chat.text = "Salman: Assalamualaikum! I am ready. ❤️\n\n"
        chat.textSize = 17f
        chat.setTextColor(Color.WHITE)
        chat.setPadding(15, 20, 15, 20)

        val scroll = ScrollView(this)
        scroll.addView(chat)
        scroll.setBackgroundColor(Color.rgb(12, 24, 42))

        input = EditText(this)
        input.hint = "Message Salman..."
        input.setTextColor(Color.WHITE)
        input.setHintTextColor(Color.GRAY)
        input.textSize = 16f
        input.setPadding(15, 12, 15, 12)
        input.maxLines = 3
        input.setSingleLine(false)

        sendButton = Button(this)
        sendButton.text = "SEND MESSAGE"

        val voiceButton = Button(this)
        voiceButton.text = "TALK TO SALMAN"

        layout.addView(title)
        layout.addView(status)

        layout.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        layout.addView(
            input,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        layout.addView(
            sendButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        layout.addView(
            voiceButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        setContentView(layout)

        sendButton.setOnClickListener {
            val message = input.text.toString().trim()

            if (message.isNotEmpty()) {
                input.text.clear()
                appendChat("You: $message\n\n")
                appendChat("Salman: Thinking...\n\n")
                sendToGemini(message)
            }
        }

        voiceButton.setOnClickListener {
            val intent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Talk to Salman"
            )

            try {
                startActivityForResult(intent, 100)
            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "Voice unavailable",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun appendChat(message: String) {
        chat.append(message)
    }

    private fun sendToGemini(message: String) {

        sendButton.isEnabled = false

        thread {

            var connection: HttpURLConnection? = null

            try {

                connection = URL(BACKEND_URL)
                    .openConnection() as HttpURLConnection

                connection.instanceFollowRedirects = false
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.connectTimeout = 20000
                connection.readTimeout = 60000

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
                )

                val json = JSONObject()
                json.put("message", message)

                connection.outputStream.use {
                    it.write(
                        json.toString().toByteArray(Charsets.UTF_8)
                    )
                }

                val firstCode = connection.responseCode

                val responseText: String

                if (firstCode in 300..399) {

                    val redirectUrl =
                        connection.getHeaderField("Location")
                            ?: throw Exception("Redirect URL missing")

                    connection.disconnect()

                    val redirected =
                        URL(redirectUrl).openConnection()
                            as HttpURLConnection

                    try {
                        redirected.instanceFollowRedirects = false
                        redirected.requestMethod = "GET"
                        redirected.connectTimeout = 20000
                        redirected.readTimeout = 60000

                        val code = redirected.responseCode

                        val stream = if (code in 200..299) {
                            redirected.inputStream
                        } else {
                            redirected.errorStream
                        }

                        val body = stream?.bufferedReader()
                            ?.use { it.readText() } ?: ""

                        if (code !in 200..299) {
                            throw Exception("Server error: $code")
                        }

                        responseText = body

                    } finally {
                        redirected.disconnect()
                    }

                } else {

                    val stream = if (firstCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }

                    val body = stream?.bufferedReader()
                        ?.use { it.readText() } ?: ""

                    if (firstCode !in 200..299) {
                        throw Exception("Server error: $firstCode")
                    }

                    responseText = body
                }

                val result = JSONObject(responseText)

                if (result.has("error")) {
                    throw Exception(result.optString("error"))
                }

                val candidates = result.optJSONArray("candidates")
                    ?: throw Exception("Gemini response not found")

                if (candidates.length() == 0) {
                    throw Exception("Gemini returned no answer")
                }

                val parts = candidates
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")

                val answer = StringBuilder()

                for (i in 0 until parts.length()) {
                    val part = parts.optJSONObject(i)
                    val text = part?.optString("text", "") ?: ""

                    if (text.isNotBlank()) {
                        answer.append(text)
                    }
                }

                val reply = answer.toString()

                if (reply.isBlank()) {
                    throw Exception("Empty AI response")
                }

                runOnUiThread {

                    appendChat("Salman: $reply\n\n")

                    speaker?.speak(
                        reply,
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "salman_reply"
                    )

                    sendButton.isEnabled = true
                }

            } catch (e: Exception) {

                runOnUiThread {
                    appendChat(
                        "Salman: Connection error: " +
                        (e.message ?: "Please try again") +
                        "\n\n"
                    )

                    sendButton.isEnabled = true
                }

            } finally {
                connection?.disconnect()
            }
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {

            val result = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            val message = result?.firstOrNull() ?: ""

            input.setText(message)

            if (message.isNotBlank()) {
                sendButton.performClick()
            }
        }
    }

    override fun onDestroy() {
        speaker?.stop()
        speaker?.shutdown()
        super.onDestroy()
    }
}
