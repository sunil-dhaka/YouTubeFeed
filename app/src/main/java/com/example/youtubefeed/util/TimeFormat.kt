package com.example.youtubefeed.util

import java.util.concurrent.TimeUnit

object TimeFormat {
    fun relative(timestampMs: Long, now: Long = System.currentTimeMillis()): String {
        if (timestampMs <= 0) return ""
        val diff = (now - timestampMs).coerceAtLeast(0)
        val mins = TimeUnit.MILLISECONDS.toMinutes(diff)
        val hours = TimeUnit.MILLISECONDS.toHours(diff)
        val days = TimeUnit.MILLISECONDS.toDays(diff)
        return when {
            mins < 1 -> "just now"
            mins < 60 -> "${mins}m ago"
            hours < 24 -> "${hours}h ago"
            days < 7 -> "${days}d ago"
            days < 30 -> "${days / 7}w ago"
            days < 365 -> "${days / 30}mo ago"
            else -> "${days / 365}y ago"
        }
    }
}
