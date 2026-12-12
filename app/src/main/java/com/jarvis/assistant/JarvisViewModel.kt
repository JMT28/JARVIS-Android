
package com.jarvis.assistant

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.assistant.data.JarvisDatabase
import com.jarvis.assistant.data.MessageRepository
import com.jarvis.assistant.data.UserPreferencesRepository
import com.jarvis.assistant.memory.MemoryCommandHandler
import com.jarvis.assistant.memory.MemoryManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JarvisViewModel(application: Application) : AndroidViewModel(application) {

    private val database = JarvisDatabase.getDatabase(application)

    private val memoryManager =
        MemoryManager(database.memoryDao())

    private val memoryHandler =
        MemoryCommandHandler(memoryManager)

    private val messageRepository =
        MessageRepository(database.messageDao())

    private val preferencesRepository =
        UserPreferencesRepository(application)

    private val secureTokenStore =
        SecureTokenStore(application)

    private val reminderManager =
        ReminderManager(application)

    private val reminderHandler =
        ReminderCommandHandler(reminderManager)

    private val assistantEngine = AssistantEngine(
        reminderHandler = reminderHandler,
        memoryHandler = memoryHandler
    )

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

            val onlineProvider = secureTokenStore.getToken()?.let { token ->
                RenderResponseProvider(
                    baseUrl = JarvisConfig.BASE_URL,
                    apiToken = token
                )
            }

            val response = try {
                assistantEngine.respond(
                    message = message,
                    addressForm = addressForm.value,
                    onlineProvider = onlineProvider
                )
            } catch (e: Exception) {
                "Não consegui me conectar ao servidor, senhor. " +
                    "Verifique sua conexão e tente novamente. " +
                    "Detalhe: ${e.message ?: "erro desconhecido"}"
            }

            messageRepository.saveMessage("assistant", response)
        }
    }

    fun saveApiToken(token: String) {
        viewModelScope.launch {
            secureTokenStore.saveToken(token.trim())
        }
    }

    fun hasApiToken(): Boolean {
        return secureTokenStore.getToken() != null
    }
}
