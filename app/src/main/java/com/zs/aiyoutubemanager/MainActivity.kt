
package com.zs.aiyoutubemanager

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val navy = Color.rgb(18, 28, 48)
    private val blue = Color.rgb(45, 105, 220)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 22)
            setBackgroundColor(Color.rgb(245, 247, 251))
        }

        val title = TextView(this).apply {
            text = "ZS AI YouTube Manager"
            textSize = 24f
            setTextColor(navy)
            setTypeface(null, 1)
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Your YouTube Channel Assistant"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setPadding(0, 8, 0, 20)
        }
        root.addView(subtitle)

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        addButton(content, "Dashboard",
            "Channel analytics will appear after YouTube connection.")
        addButton(content, "AI Video Studio",
            "Create Shorts and long video projects.")
        addButton(content, "Thumbnail Maker",
            "Thumbnail generation will be connected in a future version.")
        addButton(content, "SEO Assistant",
            "Generate titles, descriptions and tags in a future version.")
        addButton(content, "Upload & Schedule",
            "YouTube authorization is required for uploading.")
        addButton(content, "Copyright Check",
            "Copyright risk checking cannot guarantee zero claims.")
        addButton(content, "AI Assistant",
            "Hello! Welcome to your ZS YouTube Manager test app.")

        val footer = TextView(this).apply {
            text = "ANDROID TEST VERSION 1.0"
            gravity = Gravity.CENTER
            textSize = 12f
            setTextColor(Color.GRAY)
            setPadding(0, 15, 0, 0)
        }
        root.addView(footer)

        setContentView(root)
    }

    private fun addButton(
        parent: LinearLayout,
        label: String,
        message: String
    ) {
        val button = Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(blue)
            setOnClickListener {
                android.app.AlertDialog.Builder(this@MainActivity)
                    .setTitle(label)
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .show()
            }
        }

        val params = LinearLayout.LayoutParams(-1, -2)
        params.setMargins(0, 6, 0, 6)
        parent.addView(button, params)
    }
}
