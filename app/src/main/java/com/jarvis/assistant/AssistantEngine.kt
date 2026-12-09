
package com.jarvis.assistant

class AssistantEngine {

    suspend fun respond(message: String): String {
        return LocalResponseEngine.respond(message)
    }
}
