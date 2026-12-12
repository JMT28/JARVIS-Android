package com.jarvis.assistant

object ResponseRouter {

    private val localProvider: ResponseProvider =
        LocalResponseProvider()

    suspend fun respond(message: String): String {
        return localProvider.respond(message)
    }
}
