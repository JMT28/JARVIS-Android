package com.jarvis.assistant

import android.app.Application
import kotlinx.coroutines.launch
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.assistant.memory.MemoryManager
import com.jarvis.assistant.data.JarvisDatabase
import com.jarvis.assistant.data.MessageRepository
import com.jarvis.assistant.data.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class JarvisViewModel(application: Application) : AndroidViewModel(application) {

    private val database = JarvisDatabase.getDatabase(application)

    private val memoryManager =
    MemoryManager(database.memoryDao())

    private val messageRepository =
        MessageRepository(database.messageDao())

    private val preferencesRepository =
        UserPreferencesRepository(application)
    private val reminderManager = ReminderManager(application)

private val reminderHandler =
    ReminderCommandHandler(reminderManager)

private val assistantEngine =
    AssistantEngine(reminderHandler)

    val messages = messageRepository.messages.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val addressForm = preferencesRepository.addressForm.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        "senhor"
    )
        fun saveMessage(role: String, content: String) {
        viewModelScope.launch {
            messageRepository.saveMessage(role, content)
        }
    }

    fun saveAddressForm(value: String) {
        viewModelScope.launch {
            preferencesRepository.saveAddressForm(value)
        }
    }

    fun deleteHistory() {
        viewModelScope.launch {
            messageRepository.deleteHistory()
        }
    }
    fun sendMessage(content: String) {
    val message = content.trim()

    if (message.isBlank()) return

    viewModelScope.launch {
        messageRepository.saveMessage("user", message)

        val response = assistantEngine.respond(
            message = message,
            addressForm = addressForm.value
        )

        messageRepository.saveMessage("assistant", response)
    }
    }
}
