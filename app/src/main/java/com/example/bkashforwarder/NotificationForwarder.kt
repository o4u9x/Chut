package com.example.bkashforwarder

import android.app.Notification
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

// Reads bKash and Nagad notifications from their apps (in-app and status-bar notifications).
class NotificationForwarder : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""

        // Android often shortens the notification text in one field, and the full text is in another.
        // Collect every text field and keep the longest one.
        val candidates = mutableListOf<String>()
        for (key in listOf(
            Notification.EXTRA_BIG_TEXT,
            Notification.EXTRA_TEXT,
            Notification.EXTRA_SUB_TEXT,
            Notification.EXTRA_SUMMARY_TEXT
        )) {
            extras.getCharSequence(key)?.toString()?.let { candidates.add(it) }
        }
        extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)?.let { lines ->
            candidates.add(lines.joinToString("\n") { it.toString() })
        }
        val body = candidates.maxByOrNull { it.length } ?: ""
        val full = "$title\n$body".trim()

        val fromService = isBkashOrNagad(sbn.packageName) || isBkashOrNagad(title) || hasReceiptWording(full)
        if (!fromService || !isReceivedMoney(full)) return

        val prefs = getSharedPreferences("forwarder", Context.MODE_PRIVATE)
        val url = prefs.getString("webhook", "") ?: ""
        if (url.isBlank()) return

        Thread { postToWebhook(url, full) }.start()
    }
}
