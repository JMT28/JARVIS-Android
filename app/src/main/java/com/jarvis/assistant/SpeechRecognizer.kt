
package com.jarvis.assistant

import com.k2fsa.sherpa.onnx.FeatureConfig
import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import com.k2fsa.sherpa.onnx.OfflineWhisperModelConfig
import java.io.File

class SpeechRecognizer(modelDirectory: File) {

    companion object {
        private const val SAMPLE_RATE = 16000
    }

    private val encoder = File(
        modelDirectory,
        "tiny-encoder.int8.onnx"
    )

    private val decoder = File(
        modelDirectory,
        "tiny-decoder.int8.onnx"
    )

    private val tokens = File(
        modelDirectory,
        "tiny-tokens.txt"
    )

    private val recognizer: OfflineRecognizer

    init {
        require(encoder.exists()) {
            "Modelo encoder não encontrado."
        }

        require(decoder.exists()) {
            "Modelo decoder não encontrado."
        }

        require(tokens.exists()) {
            "Arquivo tokens.txt não encontrado."
        }

        val modelConfig = OfflineModelConfig(
            whisper = OfflineWhisperModelConfig(
                encoder = encoder.absolutePath,
                decoder = decoder.absolutePath,
                language = "pt",
                task = "transcribe"
            ),
            tokens = tokens.absolutePath,
            numThreads = 2,
            debug = false,
            provider = "cpu"
        )

        val config = OfflineRecognizerConfig(
            featConfig = FeatureConfig(
                sampleRate = SAMPLE_RATE,
                featureDim = 80
            ),
            modelConfig = modelConfig,
            decodingMethod = "greedy_search"
        )

        recognizer = OfflineRecognizer(
            config = config
        )
    }

    fun transcribe(samples: FloatArray): String {
        require(samples.isNotEmpty()) {
            "O áudio está vazio."
        }

        val stream = recognizer.createStream()

        return try {
            stream.acceptWaveform(
                samples = samples,
                sampleRate = SAMPLE_RATE
            )

            recognizer.decode(stream)

            recognizer.getResult(stream).text.trim()

        } finally {
            stream.release()
        }
    }

    fun release() {
        recognizer.release()
    }
}
