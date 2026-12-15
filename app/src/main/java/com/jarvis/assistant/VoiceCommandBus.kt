
package com.jarvis.assistant

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object VoiceCommandBus {

    private val _commands = MutableSharedFlow<String>(
        replay = 0,
        extraBufferCapacity = 5,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    val commands = _commands.asSharedFlow()

    fun send(command: String) {
        val message = command.trim()

        if (message.isNotBlank()) {
            _commands.tryEmit(message)
        }
    }
}
