package com.jarvis.assistant

interface ResponseProvider {
    suspend fun respond(message: String): String
}
