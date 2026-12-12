package com.jarvis.assistant

class AssistantEngine(
    private val reminderHandler: ReminderCommandHandler? = null
) {

    suspend fun respond(
        message: String,
        addressForm: String
    ): String {
        val response = ResponseRouter.respond(
            message = message,
            reminderHandler = reminderHandler
        )

        val treatment = addressForm.trim()

        if (treatment.isBlank()) {
            return response
        }

        return personalizeResponse(response, treatment)
    }

    private fun personalizeResponse(
        response: String,
        treatment: String
    ): String {
        return when {
            response.startsWith("Olá") ->
                response.replaceFirst("Olá", "Olá, $treatment")

            response.startsWith("Bom dia") ->
                response.replaceFirst("Bom dia", "Bom dia, $treatment")

            response.startsWith("Boa tarde") ->
                response.replaceFirst("Boa tarde", "Boa tarde, $treatment")

            response.startsWith("Boa noite") ->
                response.replaceFirst("Boa noite", "Boa noite, $treatment")

            response.startsWith("Disponha") ->
                response.replaceFirst("Disponha", "Disponha, $treatment")

            else ->
                "$treatment, ${response.replaceFirstChar { it.lowercase() }}"
        }
    }
}
