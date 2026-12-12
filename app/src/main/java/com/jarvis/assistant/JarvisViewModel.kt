
package com.jarvis.assistant

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.assistant.data.JarvisDatabase
import com.jarvis.assistant.data.MessageRepository
import com.jarvis.assistant.data.UserPreferencesRepository
import com.jarvis.assistant.memory.MemoryCommandHandler
import com.jarvis.assistant.memory.MemoryManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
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

    private val _isConnecting = MutableStateFlow(false)
    val isConnecting = _isConnecting.asStateFlow()

    private val _lastProvider = MutableStateFlow<String?>(null)
    val lastProvider = _lastProvider.asStateFlow()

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

            val token = secureTokenStore.getToken()

            val onlineProvider = token?.let {
                RenderResponseProvider(
                    baseUrl = JarvisConfig.BASE_URL,
                    apiToken = it,
                    onProviderDetected = { provider ->
                        _lastProvider.value = provider
                    }
                )
            }

            val isOnlineConversation =
                CommandClassifier.classify(message) ==
                    CommandType.AI_CONVERSATION

            _isConnecting.value =
                onlineProvider != null && isOnlineConversation

            if (isOnlineConversation) {
                _lastProvider.value = null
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
            } finally {
                _isConnecting.value = false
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
