package com.jarvis.assistant

object ResponseRouter {

    private val localProvider: ResponseProvider =
        LocalResponseProvider()

    suspend fun respond(message: String): String {

        val commandType = CommandClassifier.classify(message)

        return when (commandType) {

            CommandType.LOCAL_TOOL ->
                localProvider.respond(message)

            CommandType.AI_CONVERSATION ->
                localProvider.respond(message)

            CommandType.PROGRAMMER_AGENT ->
                localProvider.respond(message)
        }
    }
}
