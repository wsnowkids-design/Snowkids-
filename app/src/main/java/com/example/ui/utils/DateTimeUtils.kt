package com.example.ui.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateTimeUtils {
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    private val timeFormat24 = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    private val fullDateTimeFormat = SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault())

    fun formatMessageTime(timestamp: Long): String {
        return timeFormat.format(Date(timestamp)).lowercase()
    }

    fun formatChatListTime(timestamp: Long): String {
        val now = Calendar.getInstance()
        val msgTime = Calendar.getInstance().apply { timeInMillis = timestamp }

        return when {
            isSameDay(now, msgTime) -> {
                timeFormat.format(Date(timestamp)).lowercase()
            }
            isYesterday(now, msgTime) -> {
                "Yesterday"
            }
            now.get(Calendar.YEAR) == msgTime.get(Calendar.YEAR) -> {
                SimpleDateFormat("d/M/yy", Locale.getDefault()).format(Date(timestamp))
            }
            else -> {
                SimpleDateFormat("d/M/yyyy", Locale.getDefault()).format(Date(timestamp))
            }
        }
    }

    fun formatScheduledTimeRemaining(scheduledTimestamp: Long): String {
        val diff = scheduledTimestamp - System.currentTimeMillis()
        if (diff <= 0) return "Ready to deliver"

        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24

        return when {
            minutes < 1 -> "in ${seconds}s"
            minutes < 60 -> "in ${minutes}m"
            hours < 24 -> "in ${hours}h ${minutes % 60}m"
            days < 7 -> "in ${days}d"
            else -> fullDateTimeFormat.format(Date(scheduledTimestamp))
        }
    }

    fun formatFullDateTime(timestamp: Long): String {
        return fullDateTimeFormat.format(Date(timestamp))
    }

    fun formatDateHeader(timestamp: Long): String {
        val now = Calendar.getInstance()
        val msgTime = Calendar.getInstance().apply { timeInMillis = timestamp }

        return when {
            isSameDay(now, msgTime) -> "TODAY"
            isYesterday(now, msgTime) -> "YESTERDAY"
            else -> dateFormat.format(Date(timestamp)).uppercase()
        }
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.ERA) == cal2.get(Calendar.ERA) &&
                cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(cal1: Calendar, cal2: Calendar): Boolean {
        val clone = cal1.clone() as Calendar
        clone.add(Calendar.DAY_OF_YEAR, -1)
        return isSameDay(clone, cal2)
    }
}
