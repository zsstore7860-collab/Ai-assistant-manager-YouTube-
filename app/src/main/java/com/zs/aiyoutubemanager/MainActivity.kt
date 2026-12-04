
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

    private val screenBackground = Color.rgb(10, 18, 32)
    private val cardColor = Color.rgb(23, 35, 55)
    private val blue = Color.rgb(45, 170, 255)
    private val white = Color.WHITE

    private val prefs by lazy {
        getSharedPreferences("zs_settings", MODE_PRIVATE)
    }

    private var tts: TextToSpeech? = null
    private lateinit var chatLayout: LinearLayout
    private lateinit var chatScroll: ScrollView
    private lateinit var inputBox: EditText
    private lateinit var sendButton: Button

    private var sessions = JSONArray()
    private var activeSessionId = ""

    private var waitingForAI = false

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

    // ---------------- DASHBOARD ----------------

    private fun showDashboard() {
        val root = LinearLayout(this).apply {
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
            setTypeface(null, Typeface.BOLD)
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

        addCard(content, "AI Assistant", "Chat with Gemini AI") {
            openAiAssistant()
        }

        addCard(content, "Chat History", "Open your saved conversations") {
            showHistory()
        }

        addCard(content, "New Chat", "Start a fresh conversation") {
            createNewChat()
            openAiAssistant()
        }

        addCard(content, "Video Ideas", "Generate video and Shorts ideas") {
            openAiAssistantWithPrompt(
                "Give me 10 creative YouTube video and Shorts ideas. Explain in Urdu."
            )
        }

        addCard(content, "YouTube SEO", "Titles, descriptions and tags") {
            openAiAssistantWithPrompt(
                "Help me create an SEO optimized YouTube title, description and tags. Ask me for my video topic."
            )
        }

        addCard(content, "Channel Growth", "Get channel growth suggestions") {
            openAiAssistantWithPrompt(
                "Create a practical YouTube channel growth plan for me."
            )
        }

        addCard(content, "Thumbnail Ideas", "Professional thumbnail concepts") {
            openAiAssistantWithPrompt(
                "Suggest 5 attractive YouTube thumbnail concepts."
            )
        }

        addSection(content, "YOUTUBE MANAGER")

        addCard(content, "Open YouTube Studio", "Manage your channel") {
            openLink("https://studio.youtube.com")
        }

        addCard(content, "Open YouTube", "Watch YouTube videos") {
            openLink("https://www.youtube.com")
        }

        addCard(content, "AI Settings", "Manage Gemini API Key") {
            openSettings()
        }

        val footer = TextView(this).apply {
            text = "ZS AI YOUTUBE MANAGER"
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
            setTypeface(null, Typeface.BOLD)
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
            setTypeface(null, Typeface.BOLD)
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

    // ---------------- CHAT STORAGE ----------------

    private fun loadSessions() {
        try {
            val saved = prefs.getString("zs_sessions", "[]") ?: "[]"
            sessions = JSONArray(saved)

            activeSessionId = prefs.getString(
                "zs_active_session",
                ""
            ) ?: ""

            if (activeSessionId.isBlank() || getActiveSession() == null) {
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
            val session = sessions.optJSONObject(i) ?: continue

            if (session.optString("id") == activeSessionId) {
                return session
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

    private fun saveMessage(role: String, text: String) {
        val session = getActiveSession() ?: return
        val messages = session.optJSONArray("messages") ?: JSONArray()

        val message = JSONObject()
        message.put("role", role)
        message.put("text", text)
        message.put("time", System.currentTimeMillis())

        messages.put(message)
        session.put("messages", messages)

        if (role == "user" && session.optString("title") == "New Chat") {
            session.put("title", text.take(35))
        }

        saveSessions()
    }

    // ---------------- CHAT SCREEN ----------------

    private fun openAiAssistant() {
        waitingForAI = false

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(screenBackground)
            setPadding(12, 12, 12, 12)
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(this).apply {
            text = "ZS AI Assistant"
            textSize = 21f
            setTextColor(blue)
            setTypeface(null, Typeface.BOLD)
        }

        toolbar.addView(
            title,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val historyButton = Button(this).apply {
            text = "History"
            setOnClickListener { showHistory() }
        }

        val newButton = Button(this).apply {
            text = "New"
            setOnClickListener {
                createNewChat()
                openAiAssistant()
            }
        }

        toolbar.addView(historyButton)
        toolbar.addView(newButton)

        root.addView(toolbar)

        chatScroll = ScrollView(this).apply {
            isFillViewport = true
        }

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
            hint = "Apna sawal likhein..."
            setTextColor(white)
            setHintTextColor(Color.GRAY)
            textSize = 15f
            setPadding(12, 10, 12, 10)
        }

        inputRow.addView(
            inputBox,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val voiceButton = Button(this).apply {
            text = "Mic"
            setOnClickListener { startVoiceInput() }
        }

        sendButton = Button(this).apply {
            text = "Send"
            setOnClickListener { sendMessage() }
        }

        inputRow.addView(voiceButton)
        inputRow.addView(sendButton)

        root.addView(inputRow)

        setContentView(root)

        displayMessages()
    }

    private fun displayMessages() {
        if (!::chatLayout.isInitialized) return

        chatLayout.removeAllViews()

        val messages = getMessages()

        if (messages.length() == 0) {
            addMessageBubble(
                "ZS AI",
                "Assalam-o-Alaikum! Main aapka AI assistant hoon. Aap mujh se YouTube, SEO, video ideas aur kisi bhi topic par sawal kar sakte hain.",
                false
            )
        } else {
            for (i in 0 until messages.length()) {
                val item = messages.optJSONObject(i) ?: continue

                val role = item.optString("role")
                val text = item.optString("text")

                addMessageBubble(
                    if (role == "user") "You" else "ZS AI",
                    text,
                    role == "user"
                )
            }
        }

        chatScroll.post {
            chatScroll.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun addMessageBubble(
        sender: String,
        message: String,
        isUser: Boolean
    ) {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(
                if (isUser) Color.rgb(20, 65, 105)
                else cardColor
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

        container.addView(heading)
        container.addView(body)

        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        params.setMargins(0, 6, 0, 6)
        chatLayout.addView(container, params)
    }

    // ---------------- GEMINI REQUEST ----------------

    private fun sendMessage() {
        if (waitingForAI) return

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

        waitingForAI = true
        sendButton.isEnabled = false
        sendButton.text = "..."

        val loading = TextView(this).apply {
            text = "ZS AI is thinking..."
            textSize = 14f
            setTextColor(blue)
            setPadding(10, 12, 10, 12)
        }

        chatLayout.addView(loading)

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

                val contents = JSONArray()
                val messages = getMessages()

                // Keep the most recent 40 messages as AI context.
                val start = (messages.length() - 40).coerceAtLeast(0)

                for (i in start until messages.length()) {
                    val item = messages.getJSONObject(i)

                    val role = item.optString("role")
                    val text = item.optString("text")

                    val parts = JSONArray().put(
                        JSONObject().put("text", text)
                    )

                    contents.put(
                        JSONObject()
                            .put(
                                "role",
                                if (role == "assistant") "model" else "user"
                            )
                            .put("parts", parts)
                    )
                }

                val requestBody = JSONObject()
                    .put("contents", contents)
                    .put(
                        "generationConfig",
                        JSONObject()
                            .put("temperature", 0.7)
                            .put("maxOutputTokens", 2048)
                    )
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
                    saveMessage("assistant", answer)

                    waitingForAI = false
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
                    waitingForAI = false
                    sendButton.isEnabled = true
                    sendButton.text = "Send"

                    loading.text = "AI Error:\n${e.message}"
                    loading.setTextColor(Color.RED)
                }
            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun openAiAssistantWithPrompt(prompt: String) {
        openAiAssistant()
        inputBox.setText(prompt)
    }

    // ---------------- CHAT HISTORY ----------------

    private fun showHistory() {
        val titles = ArrayList<String>()
        val ids = ArrayList<String>()

        for (i in sessions.length() - 1 downTo 0) {
            val session = sessions.optJSONObject(i) ?: continue

            ids.add(session.optString("id"))
            titles.add(
                session.optString("title", "New Chat")
            )
        }

        if (titles.isEmpty()) {
            Toast.makeText(
                this,
                "No saved conversations",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Chat History")
            .setItems(titles.toTypedArray()) { _, which ->
                activeSessionId = ids[which]
                saveSessions()
                openAiAssistant()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    // ---------------- SETTINGS ----------------

    private fun openSettings() {
        val input = EditText(this).apply {
            hint = "Gemini API Key"
            setText(prefs.getString("gemini_key", ""))
            setTextColor(white)
            setHintTextColor(Color.GRAY)
        }

        AlertDialog.Builder(this)
            .setTitle("Gemini AI Settings")
            .setMessage("Enter your Gemini API key.")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val key = input.text.toString().trim()

                if (key.isBlank()) {
                    Toast.makeText(
                        this,
                        "API key cannot be empty",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    prefs.edit()
                        .putString("gemini_key", key)
                        .apply()

                    Toast.makeText(
                        this,
                        "Gemini API key saved",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ---------------- VOICE INPUT ----------------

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

            intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Apna sawal boliye"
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

    // ---------------- LINKS ----------------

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
                "Link open nahi ho saka.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ---------------- CLEANUP ----------------

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
