package com.example.bkashforwarder

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// Posts {"content": text} to a Discord webhook. Returns true if Discord accepted it.
fun postToWebhook(url: String, content: String): Boolean {
    return try {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.connectTimeout = 15000
        conn.readTimeout = 15000
        conn.doOutput = true
        conn.setRequestProperty("Content-Type", "application/json")
        conn.outputStream.use {
            it.write(JSONObject().put("content", content).toString().toByteArray())
        }
        val ok = conn.responseCode in 200..299
        conn.disconnect()
        ok
    } catch (e: Exception) {
        false
    }
}
