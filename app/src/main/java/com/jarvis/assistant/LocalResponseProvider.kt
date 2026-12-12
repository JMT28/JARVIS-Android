package com.jarvis.assistant

class LocalResponseProvider : ResponseProvider {

    override suspend fun respond(message: String): String {
        return LocalResponseEngine.respond(message)
    }
}
