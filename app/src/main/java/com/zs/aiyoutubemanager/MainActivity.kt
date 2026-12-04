
package com.zs.aiyoutubemanager

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.concurrent.thread

class MainActivity : Activity() {

    private val bg = Color.rgb(10, 18, 32)
    private val card = Color.rgb(23, 35, 55)
    private val blue = Color.rgb(45, 170, 255)
    private val white = Color.WHITE

    private val prefs by lazy {
        getSharedPreferences("zs_settings", MODE_PRIVATE)
    }

    private var tts: TextToSpeech? = null
    private var waiting = false

    private lateinit var chatLayout: LinearLayout
    private lateinit var chatScroll: ScrollView
    private lateinit var inputBox: EditText
    private lateinit var sendButton: Button

    private var sessions = JSONArray()
    private var activeSessionId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadSessions()

        tts = TextToSpeech(this) {
            if (it == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }

        showDashboard()
    }

    private fun showDashboard() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 25, 20, 20)
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val heading = TextView(this).apply {
            text = "ZS AI"
            textSize = 32f
            setTextColor(blue)
            setTypeface(null, Typeface.BOLD)
        }

        content.addView(heading)

        val subtitle = TextView(this).apply {
            text = "YOUTUBE MANAGER + AI MURSHED"
            textSize = 15f
            setTextColor(white)
            setPadding(0, 8, 0, 20)
        }

        content.addView(subtitle)

        addCard(content, "AI Murshid", "Your personal Gemini AI assistant") {
            openAssistant()
        }

        addCard(content, "New Chat", "Start a new conversation") {
            createNewChat()
            openAssistant()
        }

        addCard(content, "Chat History", "Saved conversations") {
            showHistory()
        }

        addCard(content, "YouTube SEO", "Titles, descriptions and tags") {
            openAssistantWithPrompt(
                "Help me create professional YouTube SEO. Ask for my video topic."
            )
        }

        addCard(content, "Video Ideas", "Create video and Shorts ideas") {
            openAssistantWithPrompt(
                "Give me 10 creative YouTube video ideas in Urdu."
            )
        }

        addCard(content, "Channel Growth", "Grow your YouTube channel") {
            openAssistantWithPrompt(
                "Create a practical YouTube channel growth plan."
            )
        }

        addCard(content, "Thumbnail Ideas", "Professional thumbnail concepts") {
            openAssistantWithPrompt(
                "Suggest professional YouTube thumbnail ideas."
            )
        }

        addCard(content, "YouTube Studio", "Manage your channel") {
            openLink("https://studio.youtube.com")
        }

        addCard(content, "AI Settings", "Gemini API configuration") {
            openSettings()
        }

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        setContentView(root)
    }

    private fun addCard(
        parent: LinearLayout,
        title: String,
        detail: String,
        action: () -> Unit
    ) {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 16)
            setBackgroundColor(card)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        val name = TextView(this).apply {
            text = title
            textSize = 18f
            setTextColor(white)
            setTypeface(null, Typeface.BOLD)
        }

        val description = TextView(this).apply {
            text = detail
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 5, 0, 0)
        }

        item.addView(name)
        item.addView(description)

        val params = LinearLayout.LayoutParams(-1, -2)
        params.setMargins(0, 7, 0, 7)
        parent.addView(item, params)
    }

    // CHAT STORAGE

    private fun loadSessions() {
        try {
            sessions = JSONArray(
                prefs.getString("zs_sessions", "[]") ?: "[]"
            )

            activeSessionId =
                prefs.getString("zs_active_session", "") ?: ""

            if (getActiveSession() == null) {
                createNewChat()
            }
        } catch (e: Exception) {
            sessions = JSONArray()
            createNewChat()
        }
    }

    private fun saveSessions() {
        prefs.edit()
            .putString("zs_sessions", sessions.toString())
            .putString("zs_active_session", activeSessionId)
            .apply()
    }

    private fun getActiveSession(): JSONObject? {
        for (i in 0 until sessions.length()) {
            val item = sessions.optJSONObject(i) ?: continue
            if (item.optString("id") == activeSessionId) {
                return item
            }
        }
        return null
    }

    private fun createNewChat() {
        val session = JSONObject()
        activeSessionId = System.currentTimeMillis().toString()

        session.put("id", activeSessionId)
        session.put("title", "New Chat")
        session.put("messages", JSONArray())

        sessions.put(session)
        saveSessions()
    }

    private fun getMessages(): JSONArray {
        return getActiveSession()?.optJSONArray("messages")
            ?: JSONArray()
    }

    private fun saveMessage(role: String, message: String) {
        val session = getActiveSession() ?: return
        val messages = session.optJSONArray("messages") ?: JSONArray()

        val item = JSONObject()
        item.put("role", role)
        item.put("text", message)
        item.put("time", System.currentTimeMillis())

        messages.put(item)
        session.put("messages", messages)

        if (role == "user" &&
            session.optString("title") == "New Chat"
        ) {
            session.put("title", message.take(35))
        }

        saveSessions()
    }

    // AI MURSHED CHAT

    private fun openAssistant() {
        waiting = false

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 12)
            setBackgroundColor(bg)
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(this).apply {
            text = "AI MURSHED"
            textSize = 20f
            setTextColor(blue)
            setTypeface(null, Typeface.BOLD)
        }

        toolbar.addView(title, LinearLayout.LayoutParams(0, -2, 1f))

        val history = Button(this).apply {
            text = "History"
            setOnClickListener { showHistory() }
        }

        val newChat = Button(this).apply {
            text = "New"
            setOnClickListener {
                createNewChat()
                openAssistant()
            }
        }

        toolbar.addView(history)
        toolbar.addView(newChat)
        root.addView(toolbar)

        chatScroll = ScrollView(this)

        chatLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 12, 5, 12)
        }

        chatScroll.addView(chatLayout)

        root.addView(
            chatScroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        inputBox = EditText(this).apply {
            hint = "مرشد سے سوال پوچھیں..."
            setTextColor(white)
            setHintTextColor(Color.GRAY)
            textSize = 15f
        }

        inputRow.addView(
            inputBox,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val mic = Button(this).apply {
            text = "Mic"
            setOnClickListener { startVoiceInput() }
        }

        sendButton = Button(this).apply {
            text = "Send"
            setOnClickListener { sendMessage() }
        }

        inputRow.addView(mic)
        inputRow.addView(sendButton)
        root.addView(inputRow)

        setContentView(root)
        displayMessages()
    }

    private fun displayMessages() {
        chatLayout.removeAllViews()

        val messages = getMessages()

        if (messages.length() == 0) {
            addBubble(
                "AI MURSHED",
                "السلام علیکم! میں آپ کا AI مرشد ہوں۔ " +
                "آپ مجھ سے اردو یا انگریزی میں بات کر سکتے ہیں۔",
                false
            )
        }

        for (i in 0 until messages.length()) {
            val item = messages.optJSONObject(i) ?: continue
            val role = item.optString("role")

            addBubble(
                if (role == "user") "YOU" else "AI MURSHED",
                item.optString("text"),
                role == "user"
            )
        }

        chatScroll.post {
            chatScroll.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun addBubble(
        sender: String,
        message: String,
        isUser: Boolean
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(
                if (isUser) Color.rgb(20, 65, 105) else card
            )
        }

        val heading = TextView(this).apply {
            text = sender
            textSize = 12f
            setTextColor(blue)
            setTypeface(null, Typeface.BOLD)
        }

        val body = TextView(this).apply {
            text = message
            textSize = 15f
            setTextColor(white)
            setPadding(0, 6, 0, 0)
        }

        box.addView(heading)
        box.addView(body)

        val params = LinearLayout.LayoutParams(-1, -2)
        params.setMargins(0, 6, 0, 6)
        chatLayout.addView(box, params)
    }

    // GEMINI AI REQUEST

    private fun sendMessage() {
        if (waiting) return

        val question = inputBox.text.toString().trim()
        if (question.isBlank()) return

        val apiKey = prefs.getString("gemini_key", "") ?: ""

        if (apiKey.isBlank()) {
            openSettings()
            return
        }

        saveMessage("user", question)
        inputBox.setText("")
        displayMessages()

        waiting = true
        sendButton.isEnabled = false
        sendButton.text = "..."

        val loading = TextView(this).apply {
            text = "AI Murshid is thinking..."
            setTextColor(blue)
            setPadding(10, 12, 10, 12)
        }

        chatLayout.addView(loading)

        val historySnapshot = getMessages().toString()

        thread {
            var connection: HttpURLConnection? = null

            try {
                val url = URL(
                    "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"
                )

                connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.connectTimeout = 20000
                connection.readTimeout = 60000
                connection.doOutput = true

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
                )

                connection.setRequestProperty(
                    "x-goog-api-key",
                    apiKey
                )

                val messages = JSONArray(historySnapshot)
                val contents = JSONArray()

                val start = (messages.length() - 40).coerceAtLeast(0)

                for (i in start until messages.length()) {
                    val item = messages.getJSONObject(i)
                    val role = item.optString("role")

                    contents.put(
                        JSONObject()
                            .put(
                                "role",
                                if (role == "assistant") "model" else "user"
                            )
                            .put(
                                "parts",
                                JSONArray().put(
                                    JSONObject().put(
                                        "text",
                                        item.optString("text")
                                    )
                                )
                            )
                    )
                }

                val systemInstruction = JSONObject()
                    .put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put(
                                "text",
                                """
                                You are AI Murshid, the intelligent assistant
                                inside ZS AI YouTube Manager.

                                Help the user with YouTube management,
                                video ideas, SEO, titles, descriptions,
                                tags, thumbnails, channel growth,
                                programming and general questions.

                                Respond in Urdu when the user speaks Urdu.
                                Respond in English when the user speaks English.
                                Be respectful, clear, practical and helpful.

                                Never claim to have performed an action
                                unless an available tool actually performed it.
                                Never ask users to share passwords or secret keys.
                                """.trimIndent()
                            )
                        )
                    )

                val request = JSONObject()
                    .put("systemInstruction", systemInstruction)
                    .put("contents", contents)
                    .put(
                        "generationConfig",
                        JSONObject()
                            .put("temperature", 0.7)
                            .put("maxOutputTokens", 2048)
                    )

                connection.outputStream.use {
                    it.write(request.toString().toByteArray(Charsets.UTF_8))
                }

                val code = connection.responseCode

                val stream = if (code in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = stream.bufferedReader().use {
                    it.readText()
                }

                if (code !in 200..299) {
                    throw Exception("API Error $code: $response")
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
                    saveMessage("assistant", answer)

                    waiting = false
                    sendButton.isEnabled = true
                    sendButton.text = "Send"

                    displayMessages()

                    tts?.speak(
                        answer.take(3000),
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "zs_answer"
                    )
                }

            } catch (e: Exception) {
                runOnUiThread {
                    waiting = false
                    sendButton.isEnabled = true
                    sendButton.text = "Send"

                    loading.text = "AI Error: ${e.message}"
                    loading.setTextColor(Color.RED)
                }
            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun openAssistantWithPrompt(prompt: String) {
        openAssistant()
        inputBox.setText(prompt)
    }

    // CHAT HISTORY

    private fun showHistory() {
        val titles = ArrayList<String>()
        val ids = ArrayList<String>()

        for (i in sessions.length() - 1 downTo 0) {
            val item = sessions.optJSONObject(i) ?: continue
            ids.add(item.optString("id"))
            titles.add(item.optString("title", "New Chat"))
        }

        if (titles.isEmpty()) return

        AlertDialog.Builder(this)
            .setTitle("Chat History")
            .setItems(titles.toTypedArray()) { _, which ->
                activeSessionId = ids[which]
                saveSessions()
                openAssistant()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    // SETTINGS

    private fun openSettings() {
        val input = EditText(this).apply {
            hint = "Gemini API Key"
            setText(prefs.getString("gemini_key", ""))
            setTextColor(white)
        }

        AlertDialog.Builder(this)
            .setTitle("Gemini AI Settings")
            .setMessage("Enter your Gemini API key.")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val key = input.text.toString().trim()

                if (key.isNotBlank()) {
                    prefs.edit()
                        .putString("gemini_key", key)
                        .apply()

                    Toast.makeText(
                        this,
                        "API Key Saved",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // VOICE INPUT

    private fun startVoiceInput() {
        try {
            val intent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            )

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
                "Voice input unavailable",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    @Deprecated("Deprecated Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val spoken = data
                ?.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                )
                ?.firstOrNull()

            if (!spoken.isNullOrBlank() && ::inputBox.isInitialized) {
                inputBox.setText(spoken)
                inputBox.setSelection(inputBox.text.length)
            }
        }
    }

    // LINKS

    private fun openLink(link: String) {
        try {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    android.net.Uri.parse(link)
                )
            )
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Link could not open",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
