package com.jarvis.assistant

object CommandClassifier {

    fun classify(message: String): CommandType {
        val text = message.trim().lowercase()

        return when {
            text.startsWith("programar ") ||
            text.startsWith("criar código ") ||
            text.startsWith("desenvolver aplicativo ") ->
                CommandType.PROGRAMMER_AGENT

            text == "que horas são?" ||
            text.startsWith("raiz de ") ||
            text.startsWith("raiz quadrada de ") ||
            text.startsWith("a raiz de ") ||
            text.startsWith("a raiz quadrada de ") ||
            text == "que dia é hoje?" ||
            text.startsWith("calcule ") ||
            text.startsWith("quanto é ") ->
                CommandType.LOCAL_TOOL

            else ->
                CommandType.AI_CONVERSATION
        }
    }
}
