
package com.jarvis.assistant

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class VoiceDiagnosticState(
    val status: String = "Aguardando palavra JARVIS...",
    val transcription: String = "Nenhuma fala reconhecida ainda."
)

object VoiceDiagnostic {

    private val _state = MutableStateFlow(
        VoiceDiagnosticState()
    )

    val state: StateFlow<VoiceDiagnosticState> =
        _state.asStateFlow()

    fun updateStatus(status: String) {
        _state.value = _state.value.copy(
            status = status
        )
    }

    fun updateTranscription(text: String) {
        _state.value = _state.value.copy(
            transcription = text.ifBlank {
                "Nenhuma fala reconhecida."
            }
        )
    }

    fun reset() {
        _state.value = VoiceDiagnosticState()
    }
}
