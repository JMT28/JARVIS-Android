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

        // Criar lembrete
        if (
            text.startsWith("me lembre") ||
            text.startsWith("me lembra") ||
            text.startsWith("crie um lembrete") ||
            text.startsWith("criar lembrete")
        ) {

            val triggerAt = ReminderTimeParser.parse(message)
                ?: return "Não consegui identificar o horário. Tente informar algo como: amanhã às 9h."

            val title = text
                .replaceFirst(Regex("""^me lembre(?:-me)? de\s*"""), "")
                .replaceFirst(Regex("""^me lembra de\s*"""), "")
                .replaceFirst(Regex("""^crie um lembrete(?: para)?\s*"""), "")
                .replaceFirst(Regex("""^criar lembrete(?: para)?\s*"""), "")
                .replace(Regex("""\s*(?:às|as)\s*\d{1,2}(?::\d{2})?\s*h?.*$"""), "")
                .trim()
                .trimEnd('.', '!', '?')

            if (title.isBlank()) {
                return "O que você gostaria que eu lembrasse?"
            }

            val created = reminderManager.createReminder(
                title = title,
                triggerAtMillis = triggerAt
            )

            return if (created) {
                "Certo! Vou lembrar você de $title no horário solicitado."
            } else {
                "Não consegui agendar o lembrete. Verifique a permissão de alarmes."
            }
        }

        return null
    }
}
