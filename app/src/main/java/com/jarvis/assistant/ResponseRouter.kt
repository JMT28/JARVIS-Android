package com.jarvis.assistant

object ResponseRouter {

    private val localProvider: ResponseProvider =
        LocalResponseProvider()

    private val localToolProvider =
        LocalToolProvider()

    suspend fun respond(
        message: String,
        reminderHandler: ReminderCommandHandler? = null
    ): String {

        val commandType = CommandClassifier.classify(message)

        return when (commandType) {

            CommandType.LOCAL_TOOL ->
                localToolProvider.execute(
                    message = message,
                    reminderHandler = reminderHandler
                ) ?: localProvider.respond(message)

            CommandType.AI_CONVERSATION ->
                localProvider.respond(message)

            CommandType.PROGRAMMER_AGENT ->
                localProvider.respond(message)
        }
    }
}
