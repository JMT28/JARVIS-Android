package com.jarvis.assistant

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.first

class ReminderCommandHandler(
    private val reminderManager: ReminderManager
) {

    suspend fun handle(message: String): String? {

        val text = message.trim().lowercase()

        // Listar lembretes
        if (
            text.startsWith("quais são meus lembretes") ||
            text.startsWith("quais sao meus lembretes") ||
            text.startsWith("listar lembretes")
        ) {
            val reminders = reminderManager.observeReminders().first()

            if (reminders.isEmpty()) {
                return "Você não tem lembretes cadastrados."
            }

            val formatter = DateTimeFormatter
                .ofPattern("dd/MM/yyyy 'às' HH:mm", Locale("pt", "BR"))
                .withZone(ZoneId.systemDefault())

            return buildString {
                append("Seus lembretes:\n")

                reminders.forEach { reminder ->
                    append("\n${reminder.id} - ${reminder.title}")
                    append("\n   ${formatter.format(Instant.ofEpochMilli(reminder.triggerAtMillis))}\n")
                }
            }
        }

        // Cancelar lembrete
        if (
            text.startsWith("cancele o lembrete") ||
            text.startsWith("cancelar lembrete")
        ) {
            val id = Regex("""(\d+)""")
                .find(text)
                ?.value
                ?.toIntOrNull()
                ?: return "Informe o número do lembrete que deseja cancelar."

            return if (reminderManager.cancelReminder(id)) {
                "Lembrete $id cancelado com sucesso."
            } else {
                "Não encontrei o lembrete $id."
            }
        }

        return null
    }
}
