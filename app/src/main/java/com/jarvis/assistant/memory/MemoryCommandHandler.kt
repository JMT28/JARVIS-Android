
package com.jarvis.assistant.memory

class MemoryCommandHandler(
    private val memoryManager: MemoryManager
) {

    suspend fun handle(message: String): String? {

        val text = message.trim().lowercase()

        // SALVAR MEMÓRIA

        val savePrefixes = listOf(
            "lembre-se que ",
            "lembre que ",
            "guarde que ",
            "memorize que ",
            "salve na memória que ",
            "salve na memoria que "
        )

        for (prefix in savePrefixes) {
            if (text.startsWith(prefix)) {

                val content = message.trim()
                    .substring(prefix.length)
                    .trim()

                if (content.isBlank()) {
                    return "Não encontrei nenhuma informação para guardar."
                }

                val id = memoryManager.save(content)

                return "Informação salva na minha memória. Identificador: $id."
            }
        }

        // LISTAR MEMÓRIAS

        if (
            text == "o que você lembra?" ||
            text == "o que voce lembra?" ||
            text == "listar memórias" ||
            text == "listar memorias" ||
            text == "minhas memórias" ||
            text == "minhas memorias"
        ) {

            val memories = memoryManager.getAll()

            if (memories.isEmpty()) {
                return "Ainda não tenho nenhuma memória armazenada."
            }

            return buildString {
                appendLine("Encontrei ${memories.size} memórias:")

                memories.take(20).forEach { memory ->
                    appendLine()
                    appendLine(
                        "[${memory.id}] ${memory.content}"
                    )
                    appendLine("Categoria: ${memory.category}")
                }

                if (memories.size > 20) {
                    appendLine()
                    append("Existem mais ${memories.size - 20} memórias.")
                }
            }
        }

        // PESQUISAR MEMÓRIAS

        val searchPrefixes = listOf(
            "o que você lembra sobre ",
            "o que voce lembra sobre ",
            "procure na memória sobre ",
            "procure na memoria sobre ",
            "pesquise na memória sobre ",
            "pesquise na memoria sobre "
        )

        for (prefix in searchPrefixes) {

            if (text.startsWith(prefix)) {

                val query = message.trim()
                    .substring(prefix.length)
                    .trim()
                    .removeSuffix("?")
                    .trim()

                if (query.isBlank()) {
                    return "Sobre qual assunto devo pesquisar?"
                }

                val results = memoryManager.search(query)

                if (results.isEmpty()) {
                    return "Não encontrei memórias sobre $query."
                }

                return buildString {
                    appendLine("Encontrei ${results.size} informações:")

                    results.forEach { memory ->
                        appendLine()
                        appendLine("[${memory.id}] ${memory.content}")
                    }
                }
            }
        }

        return null
    }
}
