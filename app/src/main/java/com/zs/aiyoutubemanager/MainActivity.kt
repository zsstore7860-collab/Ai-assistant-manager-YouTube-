
package com.zs.aiyoutubemanager

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.concurrent.thread

class MainActivity : Activity() {

    private val screenBackground = Color.rgb(10, 18, 32)
    private val cardColor = Color.rgb(23, 35, 55)
    private val blue = Color.rgb(45, 170, 255)
    private val white = Color.WHITE

    private lateinit var root: LinearLayout
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) {
            tts?.language = Locale.US
        }

        showDashboard()
    }

    private fun showDashboard() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 28, 20, 20)
            setBackgroundColor(screenBackground)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val heading = TextView(this).apply {
            text = "ZS AI"
            textSize = 32f
            setTextColor(blue)
            setTypeface(null, 1)
        }
        content.addView(heading)

        val subtitle = TextView(this).apply {
            text = "YOUTUBE MANAGER"
            textSize = 17f
            setTextColor(white)
            setPadding(0, 5, 0, 5)
        }
        content.addView(subtitle)

        val description = TextView(this).apply {
            text = "Your smart YouTube channel assistant"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 0, 0, 22)
        }
        content.addView(description)

        addSection(content, "AI TOOLS")

        addCard(content, "AI Assistant", "Ask anything about YouTube") {
            openAiAssistant()
        }

        addCard(content, "Video Ideas", "Generate new video and Shorts ideas") {
            askAI("Give me 10 creative and trending YouTube video ideas.")
        }

        addCard(content, "YouTube SEO", "Titles, descriptions and tags") {
            askAI("Create an SEO optimized YouTube title, description and tags. Ask me for my video topic.")
        }

        addCard(content, "Channel Growth", "Get suggestions to grow your channel") {
            askAI("Give me a practical YouTube channel growth plan for a beginner.")
        }

        addCard(content, "Thumbnail Ideas", "Create professional thumbnail concepts") {
            askAI("Suggest 5 attractive YouTube thumbnail concepts.")
        }

        addSection(content, "YOUTUBE MANAGER")

        addCard(content, "Open YouTube Studio", "Manage your channel") {
            openLink("https://studio.youtube.com")
        }

        addCard(content, "Open YouTube", "Watch videos and manage your account") {
            openLink("https://www.youtube.com")
        }

        addCard(content, "AI Settings", "Add your Gemini API key") {
            openSettings()
        }

        val footer = TextView(this).apply {
            text = "ZS AI YOUTUBE MANAGER  •  VERSION 1.0"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.GRAY)
            setPadding(0, 25, 0, 10)
        }
        content.addView(footer)

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        setContentView(root)
    }

    private fun addSection(parent: LinearLayout, name: String) {
        val title = TextView(this).apply {
            text = name
            textSize = 13f
            setTextColor(blue)
            setTypeface(null, 1)
            setPadding(0, 18, 0, 8)
        }
        parent.addView(title)
    }

    private fun addCard(
        parent: LinearLayout,
        title: String,
        detail: String,
        action: () -> Unit
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 16)
            setBackgroundColor(cardColor)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        val titleView = TextView(this).apply {
            text = title
            textSize = 18f
            setTextColor(white)
            setTypeface(null, 1)
        }

        val detailView = TextView(this).apply {
            text = detail
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 5, 0, 0)
        }

        card.addView(titleView)
        card.addView(detailView)

        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 6, 0, 6)
        parent.addView(card, params)
    }

    private fun openAiAssistant() {
        val input = EditText(this).apply {
            hint = "Apna sawal likhein..."
            setTextColor(white)
            setHintTextColor(Color.GRAY)
        }

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 5, 20, 5)
            addView(input)
        }

        AlertDialog.Builder(this)
            .setTitle("ZS AI Assistant")
            .setView(box)
            .setPositiveButton("Send") { _, _ ->
                val question = input.text.toString().trim()
                if (question.isNotEmpty()) askAI(question)
            }
            .setNeutralButton("Voice Input") { _, _ ->
                startVoiceInput()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun askAI(question: String) {
        val apiKey = getSharedPreferences("zs_settings", MODE_PRIVATE)
            .getString("gemini_key", "") ?: ""

        if (apiKey.isBlank()) {
            AlertDialog.Builder(this)
                .setTitle("API Key Required")
                .setMessage("Pehle AI Settings mein Gemini API key add karein.")
                .setPositiveButton("Open Settings") { _, _ ->
                    openSettings()
                }
                .setNegativeButton("Cancel", null)
                .show()
            return
        }

        val result = TextView(this).apply {
            text = "AI jawab tayar kar raha hai..."
            textSize = 16f
            setTextColor(white)
            setPadding(20, 15, 20, 15)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("ZS AI Assistant")
            .setView(result)
            .setPositiveButton("OK", null)
            .create()

        dialog.show()

        thread {
            try {
                val url = URL(
                    "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"
                )

                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.connectTimeout = 20000
                connection.readTimeout = 30000
                connection.doOutput = true
                connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
                )

                val parts = JSONArray().put(
                    JSONObject().put("text", question)
                )

                val contents = JSONArray().put(
                    JSONObject().put("parts", parts)
                )

                val requestBody = JSONObject()
                    .put("contents", contents)
                    .toString()

                connection.outputStream.use {
                    it.write(requestBody.toByteArray(Charsets.UTF_8))
                }

                val responseCode = connection.responseCode
                val stream = if (responseCode in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = stream.bufferedReader().use {
                    it.readText()
                }

                if (responseCode !in 200..299) {
                    throw Exception("API Error $responseCode: $response")
                }

                val json = JSONObject(response)
                val answer = json
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                runOnUiThread {
                    result.text = answer
                    tts?.speak(
                        answer.take(3000),
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "zs_answer"
                    )
                }

                connection.disconnect()

            } catch (e: Exception) {
                runOnUiThread {
                    result.text = "AI se rabta nahi ho saka:\n${e.message}"
                }
            }
        }
    }

    private fun openSettings() {
        val input = EditText(this).apply {
            hint = "Gemini API Key"
            setText(
                getSharedPreferences("zs_settings", MODE_PRIVATE)
                    .getString("gemini_key", "")
            )
        }

        AlertDialog.Builder(this)
            .setTitle("AI Settings")
            .setMessage("Apni Gemini API key yahan enter karein.")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                getSharedPreferences("zs_settings", MODE_PRIVATE)
                    .edit()
                    .putString("gemini_key", input.text.toString().trim())
                    .apply()

                Toast.makeText(
                    this,
                    "Settings saved",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun startVoiceInput() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "ur-PK"
            )
            startActivityForResult(intent, 100)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Voice input available nahi hai.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val spoken = data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()

            if (!spoken.isNullOrBlank()) {
                askAI(spoken)
            }
        }
    }

    private fun openLink(link: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(link)))
        } catch (e: Exception) {
            Toast.makeText(this, "Link open nahi ho saka.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
