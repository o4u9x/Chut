package com.example.bkashforwarder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("forwarder", Context.MODE_PRIVATE)
        val url = prefs.getString("webhook", "") ?: ""
        if (url.isBlank()) return

        val pending = goAsync()
        Thread {
            try {
                val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: emptyArray()
                for (sms in messages) {
                    val body = sms.messageBody ?: continue
                    val fromService = isBkashOrNagad(sms.originatingAddress)
                    if ((fromService || hasReceiptWording(body)) && isReceivedMoney(body)) {
                        postToWebhook(url, body)
                    }
                }
            } finally {
                pending.finish()
            }
        }.start()
    }
}
