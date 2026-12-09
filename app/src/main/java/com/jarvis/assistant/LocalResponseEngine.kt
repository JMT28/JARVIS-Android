
package com.jarvis.assistant

object LocalResponseEngine {

    fun respond(message: String): String {
        val text = message.trim().lowercase()

        if (text.isBlank()) {
            return "Não recebi nenhum comando."
        }

        return when {
            text.contains("oi") ||
            text.contains("olá") ||
            text.contains("ola") ->
                "Olá! Estou funcionando e pronto para receber seus comandos."

            text.contains("bom dia") ->
                "Bom dia! Como posso ajudar?"

            text.contains("boa tarde") ->
                "Boa tarde! Estou à disposição."

            text.contains("boa noite") ->
                "Boa noite! O que vamos fazer hoje?"

            text.contains("seu nome") ||
            text.contains("quem é você") ->
                "Sou o JARVIS, seu assistente pessoal."

            text.contains("obrigado") ||
            text.contains("obrigada") ->
                "Disponha! Estou aqui para ajudar."

            text.contains("ajuda") ||
            text.contains("o que você faz") ->
                "Ainda estou em desenvolvimento. Por enquanto, consigo reconhecer alguns comandos básicos."

            else ->
                "Recebi seu comando, mas ainda não tenho uma resposta para isso. Meu mecanismo de IA ainda não foi conectado."
        }
    }
}
