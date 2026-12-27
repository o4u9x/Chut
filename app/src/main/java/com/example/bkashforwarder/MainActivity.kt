package com.example.bkashforwarder

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("forwarder", MODE_PRIVATE)

        val title = TextView(this).apply { text = "bKash SMS Forwarder"; textSize = 20f }
        val input = EditText(this).apply {
            hint = "Discord webhook URL"
            setText(prefs.getString("webhook", ""))
        }
        val save = Button(this).apply { text = "Save" }
        val test = Button(this).apply { text = "Send test message" }
        val status = TextView(this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 120, 48, 48)
            addView(title)
            addView(input)
            addView(save)
            addView(test)
            addView(status)
        }
        setContentView(layout)

        if (checkSelfPermission(Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECEIVE_SMS), 1)
            status.text = "Allow SMS permission, then press Save."
        }

        save.setOnClickListener {
            prefs.edit().putString("webhook", input.text.toString().trim()).apply()
            status.text = "Saved."
        }

        test.setOnClickListener {
            val url = input.text.toString().trim()
            status.text = "Sending..."
            Thread {
                val ok = postToWebhook(url, "Forwarder test message")
                runOnUiThread {
                    status.text = if (ok) "Test sent. Check Discord." else "Failed. Check the URL."
                }
            }.start()
        }
    }
}
