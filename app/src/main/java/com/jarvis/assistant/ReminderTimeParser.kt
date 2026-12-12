package com.jarvis.assistant

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object ReminderTimeParser {

    private val timeRegex = Regex(
        """(?:às|as)\s*(\d{1,2})(?::(\d{2}))?\s*h?"""
    )

    fun parse(message: String): Long? {

        val text = message.trim().lowercase()

        val match = timeRegex.find(text) ?: return null

        val hour = match.groupValues[1].toIntOrNull()
            ?: return null

        val minute = match.groupValues[2]
            .takeIf { it.isNotBlank() }
            ?.toIntOrNull() ?: 0

        if (hour !in 0..23 || minute !in 0..59) {
            return null
        }

        val time = LocalTime.of(hour, minute)
        val today = LocalDate.now()

        val requestedDate = when {
            text.contains("amanhã") ||
            text.contains("amanha") ->
                today.plusDays(1)

            else -> today
        }

        var dateTime = LocalDateTime.of(requestedDate, time)

        if (
            requestedDate == today &&
            !dateTime.isAfter(LocalDateTime.now())
        ) {
            dateTime = dateTime.plusDays(1)
        }

        return dateTime
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }
}
