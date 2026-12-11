package com.jarvis.assistant

import android.app.Application
import kotlinx.coroutines.launch
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.assistant.data.JarvisDatabase
import com.jarvis.assistant.data.MessageRepository
import com.jarvis.assistant.data.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class JarvisViewModel(application: Application) : AndroidViewModel(application) {

    private val database = JarvisDatabase.getDatabase(application)

    private val messageRepository =
        MessageRepository(database.messageDao())

    private val preferencesRepository =
        UserPreferencesRepository(application)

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
}
