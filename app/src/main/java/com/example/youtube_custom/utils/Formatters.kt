package com.example.youtube_custom.utils

import java.text.DecimalFormat

object Formatters {
    private val oneDecimal = DecimalFormat("#.#")

    fun formatViews(views: Long): String {
        return when {
            views >= 1_000_000L -> "${oneDecimal.format(views / 1_000_000.0).replace('.', ',')} Tr lượt xem"
            views >= 1_000L -> "${oneDecimal.format(views / 1_000.0).replace('.', ',')} N lượt xem"
            else -> "$views lượt xem"
        }
    }

    fun formatCompactCount(count: Long): String {
        return when {
            count >= 1_000_000L -> "${oneDecimal.format(count / 1_000_000.0).replace('.', ',')} Tr"
            count >= 1_000L -> "${oneDecimal.format(count / 1_000.0).replace('.', ',')} N"
            else -> count.toString()
        }
    }

    fun formatSubscribers(count: Long): String = "${formatCompactCount(count)} người đăng ký"

    fun formatDurationSeconds(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%d:%02d".format(minutes, seconds)
        }
    }

    fun getInitials(name: String): String {
        return name.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "YC" }
    }
}
