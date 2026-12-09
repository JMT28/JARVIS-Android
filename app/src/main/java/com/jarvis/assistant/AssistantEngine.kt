
package com.jarvis.assistant

class AssistantEngine {

    suspend fun respond(
        message: String,
        addressForm: String
    ): String {
        val response = LocalResponseEngine.respond(message)

        return when (addressForm.lowercase()) {
            "senhor" -> personalizeAsSir(response)
            else -> response
        }
    }

    private fun personalizeAsSir(response: String): String {
        return when {
            response.startsWith("Olá") ->
                response.replaceFirst("Olá", "Olá, senhor")

            response.startsWith("Bom dia") ->
                response.replaceFirst("Bom dia", "Bom dia, senhor")

            response.startsWith("Boa tarde") ->
                response.replaceFirst("Boa tarde", "Boa tarde, senhor")

            response.startsWith("Boa noite") ->
                response.replaceFirst("Boa noite", "Boa noite, senhor")

            response.startsWith("Disponha") ->
                response.replaceFirst("Disponha", "Disponha, senhor")

            else -> "Senhor, $response"
        }
    }
}
