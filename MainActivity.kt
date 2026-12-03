package com.zs.aiyoutubemanager

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val navy = Color.rgb(18, 28, 48)
    private val blue = Color.rgb(45, 105, 220)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(245, 247, 251))
            setPadding(22, 28, 22, 22)
        }

        val header = TextView(this).apply {
            text = "ZS AI YouTube Manager"
            textSize = 24f
            setTextColor(navy)
            setTypeface(null, 1)
        }
        root.addView(header)

        val subtitle = TextView(this).apply {
            text = "Your channel assistant • Android test build"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setPadding(0, 6, 0, 20)
        }
        root.addView(subtitle)

        val channel = TextView(this).apply {
            text = "Connected channel\n@ gta-vi-67-z9k\n\nStatus: Not connected yet"
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(18, 18, 18, 18)
            setBackgroundColor(navy)
        }
        root.addView(channel, LinearLayout.LayoutParams(-1, -2))

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 14, 0, 10)
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        addSection(content, "Dashboard", "Views, subscribers and watch time will appear after YouTube API connection.")
        addButton(content, "AI Video Studio") { show("Video Studio", "Video creation tools will be connected in the next development stage.") }
        addButton(content, "Create Thumbnail") { show("Thumbnail Maker", "Thumbnail generation is not connected in this test build.") }
        addButton(content, "SEO Assistant") { show("SEO Assistant", "Enter a video topic in the next version to generate titles, descriptions and tags.") }
        addButton(content, "Upload & Schedule") { show("Upload & Schedule", "YouTube upload requires your Google authorization and YouTube Data API setup.") }
        addButton(content, "Copyright Check") { show("Copyright Check", "This feature can flag potential risks, but no tool can guarantee zero copyright claims.") }
        addButton(content, "AI Assistant") { show("AI Assistant", "Hello! I am your ZS YouTube assistant. Full AI chat and voice will be added after connecting an AI service.") }

        val footer = TextView(this).apply {
            text = "TEST VERSION 1.0 • Features are demo screens; no videos are uploaded."
            textSize = 11f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 0)
        }
        root.addView(footer)
        setContentView(root)
    }

    private fun addSection(parent: LinearLayout, title: String, body: String) {
        val t = TextView(this).apply {
            text = title
            textSize = 19f
            setTextColor(navy)
            setTypeface(null, 1)
            setPadding(0, 4, 0, 6)
        }
        parent.addView(t)
        val b = TextView(this).apply {
            text = body
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setPadding(0, 0, 0, 12)
        }
        parent.addView(b)
    }

    private fun addButton(parent: LinearLayout, label: String, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(blue)
            setOnClickListener { action() }
        }
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.setMargins(0, 5, 0, 5)
        parent.addView(button, lp)
    }

    private fun show(title: String, message: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}
