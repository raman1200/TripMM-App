package com.raman.verma.tripmmapp.core.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatDate(timeMillis: Long): String {
    val sdf = SimpleDateFormat("MMM dd,yyyy", Locale.getDefault())
    return sdf.format(Date(timeMillis))
}

fun formatTime(timeMillis: Long): String {
    val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
    return sdf.format(Date(timeMillis))
}

fun formatCurrency(amount: Double): String {
    return String.format(Locale.getDefault(),"₹ %.2f", amount)
}

fun formatRelativeTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp

    return when {
        diff < 60_000 -> "Just now"
        diff < 3600_000 -> "${diff / 60_000}m ago"
        diff < 86400_000 -> "${diff / 3600_000}h ago"
        diff < 604800_000 -> "${diff / 86400_000}d ago"
        diff < 2592000_000 -> "${diff / 604800_000}w ago"
        else -> {
            val date = Date(timestamp)
            val format = SimpleDateFormat("MMM dd", Locale.getDefault())
            format.format(date)
        }
    }
}

fun getDateGroup(dateMillis: Long?): String {
    if (dateMillis == null) return ""

    val calendar = Calendar.getInstance()
    val today = calendar.apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }.timeInMillis

    val yesterday = today - (24 * 60 * 60 * 1000)
    val transactionCal = Calendar.getInstance().apply { timeInMillis = dateMillis }
    val transactionDay = transactionCal.apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }.timeInMillis

    return when (transactionDay) {
        today -> "Today"
        yesterday -> "Yesterday"
        else -> {
            val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            sdf.format(Date(dateMillis))
        }
    }
}