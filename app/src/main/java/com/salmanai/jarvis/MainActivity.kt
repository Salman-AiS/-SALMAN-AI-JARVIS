
package com.salmanai.jarvis

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.*
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.graphics.Typeface

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(24, 40, 24, 24)
        layout.setBackgroundColor(Color.rgb(5, 12, 25))

        val title = TextView(this)
        title.text = "SALMAN AI"
        title.textSize = 34f
        title.setTextColor(Color.CYAN)
        title.typeface = Typeface.DEFAULT_BOLD
        title.gravity = Gravity.CENTER

        val subtitle = TextView(this)
        subtitle.text = "YOUR PERSONAL AI ASSISTANT"
        subtitle.textSize = 13f
        subtitle.setTextColor(Color.WHITE)
        subtitle.gravity = Gravity.CENTER

        val status = TextView(this)
        status.text = "SALMAN IS READY"
        status.textSize = 18f
        status.setTextColor(Color.GREEN)
        status.gravity = Gravity.CENTER

        val input = EditText(this)
        input.hint = "Talk to Salman..."
        input.setHintTextColor(Color.GRAY)
        input.setTextColor(Color.WHITE)
        input.setSingleLine(false)

        val button = Button(this)
        button.text = "TALK TO SALMAN"

        button.setOnClickListener {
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
        layout.addView(subtitle)
        layout.addView(status)

        layout.addView(input, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 150
        ))

        layout.addView(button)

        setContentView(layout)
    }

    override fun onActivityResult(
        requestCode: Int, resultCode: Int, data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val result = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )
            Toast.makeText(
                this, result?.firstOrNull() ?: "",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
