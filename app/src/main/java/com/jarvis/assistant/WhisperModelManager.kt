
package com.jarvis.assistant

import android.content.Context
import java.io.File

class WhisperModelManager(context: Context) {

    private val modelDirectory = File(
        context.filesDir,
        "models/whisper"
    )

    private val requiredFiles = listOf(
        "tiny-encoder.int8.onnx",
        "tiny-decoder.int8.onnx",
        "tiny-tokens.txt"
    )

    fun isModelAvailable(): Boolean {
        return requiredFiles.all { fileName ->
            val file = File(modelDirectory, fileName)
            file.exists() && file.length() > 0
        }
    }

    fun getMissingFiles(): List<String> {
        return requiredFiles.filter { fileName ->
            val file = File(modelDirectory, fileName)
            !file.exists() || file.length() == 0L
        }
    }

    fun createRecognizer(): SpeechRecognizer {
        check(isModelAvailable()) {
            "Arquivos do Whisper ausentes: ${getMissingFiles()}"
        }

        return SpeechRecognizer(modelDirectory)
    }
}
