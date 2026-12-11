package com.jarvis.assistant

object ResponseRouter {

    fun respond(message: String): String {
        return LocalResponseEngine.respond(message)
    }
}
