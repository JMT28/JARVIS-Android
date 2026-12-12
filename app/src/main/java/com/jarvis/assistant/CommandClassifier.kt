
package com.jarvis.assistant

object CommandClassifier {

    fun classify(message: String): CommandType {
        val text = message.trim().lowercase()

        return when {
            // MEMÓRIA
            text.startsWith("lembre-se que ") ||
            text.startsWith("lembre que ") ||
            text.startsWith("guarde que ") ||
            text.startsWith("memorize que ") ||
            text.startsWith("salve na memória que ") ||
            text.startsWith("salve na memoria que ") ||
            text == "o que você lembra?" ||
            text == "o que voce lembra?" ||
            text == "listar memórias" ||
            text == "listar memorias" ||
            text == "minhas memórias" ||
            text == "minhas memorias" ||
            text.startsWith("o que você lembra sobre ") ||
            text.startsWith("o que voce lembra sobre ") ||
            text.startsWith("procure na memória sobre ") ||
            text.startsWith("procure na memoria sobre ") ||
            text.startsWith("pesquise na memória sobre ") ||
            text.startsWith("pesquise na memoria sobre ") ->
                CommandType.MEMORY

            // AGENTE PROGRAMADOR
            text.startsWith("programar ") ||
            text.startsWith("criar código ") ||
            text.startsWith("desenvolver aplicativo ") ->
                CommandType.PROGRAMMER_AGENT

            // LEMBRETES
            text.startsWith("me lembre") ||
            text.startsWith("me lembra") ||
            text.startsWith("crie um lembrete") ||
            text.startsWith("criar lembrete") ||
            text.startsWith("quais são meus lembretes") ||
            text.startsWith("quais sao meus lembretes") ||
            text.startsWith("listar lembretes") ||
            text.startsWith("cancele o lembrete") ||
            text.startsWith("cancelar lembrete") ->
                CommandType.LOCAL_TOOL

            // OUTRAS FERRAMENTAS LOCAIS
            text == "que horas são?" ||
            text.startsWith("raiz de ") ||
            text.startsWith("raiz quadrada de ") ||
            text.startsWith("a raiz de ") ||
            text.startsWith("a raiz quadrada de ") ||
            text == "que dia é hoje?" ||
            text.startsWith("calcule ") ||
            text.startsWith("quanto é ") ->
                CommandType.LOCAL_TOOL

            else -> CommandType.AI_CONVERSATION
        }
    }
}
