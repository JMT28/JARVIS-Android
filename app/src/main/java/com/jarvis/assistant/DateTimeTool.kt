package com.jarvis.assistant

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateTimeTool {

    fun getCurrentDate(): String {
        val date = LocalDateTime.now()

        val formatter = DateTimeFormatter.ofPattern(
            "dd 'de' MMMM 'de' yyyy",
            Locale("pt", "BR")
        )

        return "Hoje é ${date.format(formatter)}."
    }

    fun getCurrentTime(): String {
        val time = LocalDateTime.now()

        val formatter = DateTimeFormatter.ofPattern("HH:mm")

        return "Agora são ${time.format(formatter)}."
    }
}
