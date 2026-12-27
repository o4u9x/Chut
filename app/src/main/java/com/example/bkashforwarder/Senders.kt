package com.example.bkashforwarder

// True if a sender, app name, or title belongs to bKash or Nagad (any letter case).
fun isBkashOrNagad(text: String?): Boolean {
    if (text.isNullOrBlank()) return false
    return text.contains("bkash", ignoreCase = true) || text.contains("nagad", ignoreCase = true)
}

// Only forward received-money messages, so promotions and other messages are skipped.
fun isReceivedMoney(text: String): Boolean {
    return text.contains("received", ignoreCase = true)
}

// Nagad and bKash receipts have fixed wording, so they're recognised even when the sender is a number.
fun hasReceiptWording(text: String): Boolean {
    return text.contains("You have received Tk") || text.contains("Money Received.")
}
