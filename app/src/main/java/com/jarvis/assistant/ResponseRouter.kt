
package com.jarvis.assistant

import com.jarvis.assistant.memory.MemoryCommandHandler

object ResponseRouter {

    private val localProvider: ResponseProvider = LocalResponseProvider()
    private val localToolProvider = LocalToolProvider()

    suspend fun respond(
        message: String,
        reminderHandler: ReminderCommandHandler? = null,
        memoryHandler: MemoryCommandHandler? = null,
        onlineProvider: ResponseProvider? = null
    ): String {

        val commandType = CommandClassifier.classify(message)

        return when (commandType) {

            CommandType.MEMORY ->
                memoryHandler?.handle(message)
                    ?: "Não consegui acessar minha memória."

            CommandType.LOCAL_TOOL ->
                localToolProvider.execute(message, reminderHandler)
                    ?: localProvider.respond(message)

            CommandType.AI_CONVERSATION ->
                onlineProvider?.respond(message)
                    ?: localProvider.respond(message)

            CommandType.PROGRAMMER_AGENT ->
                localProvider.respond(message)
        }
    }
}
