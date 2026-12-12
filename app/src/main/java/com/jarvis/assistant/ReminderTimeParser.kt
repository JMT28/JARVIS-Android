
package com.jarvis.assistant

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object ReminderTimeParser {

    // Números que o JARVIS consegue reconhecer por extenso.
    private val numberWords = mapOf(
        "um" to 1,
        "uma" to 1,
        "dois" to 2,
        "duas" to 2,
        "três" to 3,
        "tres" to 3,
        "quatro" to 4,
        "cinco" to 5,
        "seis" to 6,
        "sete" to 7,
        "oito" to 8,
        "nove" to 9,
        "dez" to 10,
        "onze" to 11,
        "doze" to 12,
        "treze" to 13,
        "catorze" to 14,
        "quatorze" to 14,
        "quinze" to 15,
        "dezesseis" to 16,
        "dezessete" to 17,
        "dezoito" to 18,
        "dezenove" to 19,
        "vinte" to 20,
        "trinta" to 30,
        "quarenta" to 40,
        "cinquenta" to 50,
        "sessenta" to 60
    )

    private val numberPattern =
        """(?:\d+|${numberWords.keys.joinToString("|")})"""

    // Exemplos: "daqui a 30 minutos", "em duas horas".
    private val relativeRegex = Regex(
        """(?:daqui\s+a|em)\s*($numberPattern)\s*(minutos?|horas?|dias?)\b"""
    )

    // Exemplos: "às 9h", "as 14:30", "às nove horas".
    private val timeRegex = Regex(
        """(?:às|as)\s*($numberPattern)(?::(\d{2}))?(?:\s*(?:horas?|h))?"""
    )

    fun parse(message: String): Long? {

        val text = message.trim().lowercase()

        // Primeiro, verificamos se o horário é relativo.
        val relativeMatch = relativeRegex.find(text)

        if (relativeMatch != null) {

            // Se também houver um horário específico na frase,
            // não escolhemos um deles arbitrariamente.
            if (timeRegex.containsMatchIn(text)) {
                return null
            }

            val amount = parseNumber(relativeMatch.groupValues[1])
                ?: return null

            if (amount <= 0) {
                return null
            }

            val unit = relativeMatch.groupValues[2]

            val now = LocalDateTime.now()

            val dateTime = when {
                unit.startsWith("minuto") ->
                    now.plusMinutes(amount.toLong())

                unit.startsWith("hora") ->
                    now.plusHours(amount.toLong())

                unit.startsWith("dia") ->
                    now.plusDays(amount.toLong())

                else -> return null
            }

            return toEpochMillis(dateTime)
        }

        // Se não for relativo, procuramos um horário específico.
        val match = timeRegex.find(text) ?: return null

        val hour = parseNumber(match.groupValues[1])
            ?: return null

        val minute = match.groupValues[2]
            .takeIf { it.isNotBlank() }
            ?.toIntOrNull() ?: 0

        // Validação do horário.
        if (hour !in 0..23 || minute !in 0..59) {
            return null
        }

        val time = LocalTime.of(hour, minute)
        val today = LocalDate.now()

        // Verifica se o usuário mencionou amanhã.
        val requestedDate = when {
            text.contains("amanhã") ||
            text.contains("amanha") ->
                today.plusDays(1)

            else -> today
        }

        var dateTime = LocalDateTime.of(requestedDate, time)

        // Se o horário de hoje já passou, agenda para amanhã.
        if (
            requestedDate == today &&
            !dateTime.isAfter(LocalDateTime.now())
        ) {
            dateTime = dateTime.plusDays(1)
        }

        return toEpochMillis(dateTime)
    }

    // Converte um número escrito em texto ou em algarismos.
    private fun parseNumber(value: String): Int? {
        return value.toIntOrNull() ?: numberWords[value]
    }

    // Converte a data e hora para milissegundos.
    private fun toEpochMillis(dateTime: LocalDateTime): Long {
        return dateTime
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }
}
