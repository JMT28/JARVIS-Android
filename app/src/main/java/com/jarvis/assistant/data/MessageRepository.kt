package com.jarvis.assistant.data

class MessageRepository(
    private val messageDao: MessageDao
) {
    val messages = messageDao.getAllMessages()

    suspend fun saveMessage(
        role: String,
        content: String
    ) {
        messageDao.insert(
            MessageEntity(
                role = role,
                content = content
            )
        )
    }

    suspend fun deleteHistory() {
        messageDao.deleteAllMessages()
    }
}
