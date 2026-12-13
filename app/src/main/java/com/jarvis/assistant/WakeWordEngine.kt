
package com.jarvis.assistant

import android.content.Context
import android.util.Log
import com.k2fsa.sherpa.onnx.FeatureConfig
import com.k2fsa.sherpa.onnx.KeywordSpotter
import com.k2fsa.sherpa.onnx.KeywordSpotterConfig
import com.k2fsa.sherpa.onnx.OnlineModelConfig
import com.k2fsa.sherpa.onnx.OnlineTransducerModelConfig

class WakeWordEngine(context: Context) {

    companion object {
        private const val TAG = "WakeWordEngine"
        private const val SAMPLE_RATE = 16000
        private const val MODEL_DIR = "models"
    }

    private val spotter: KeywordSpotter
    val stream: com.k2fsa.sherpa.onnx.OnlineStream

    init {
        val modelConfig = OnlineModelConfig(
            transducer = OnlineTransducerModelConfig(
                encoder = "$MODEL_DIR/encoder.onnx",
                decoder = "$MODEL_DIR/decoder.onnx",
                joiner = "$MODEL_DIR/joiner.onnx"
            ),
            tokens = "$MODEL_DIR/tokens.txt",
            modelType = "zipformer2",
            numThreads = 2,
            debug = false
        )

        val config = KeywordSpotterConfig(
            featConfig = FeatureConfig(
                sampleRate = SAMPLE_RATE,
                featureDim = 80
            ),
            modelConfig = modelConfig,
            keywordsFile = "$MODEL_DIR/keywords.txt",
            keywordsScore = 1.5f,
            keywordsThreshold = 0.25f
        )

        spotter = KeywordSpotter(
            assetManager = context.assets,
            config = config
        )

        stream = spotter.createStream()

        Log.i(TAG, "Reconhecedor de palavra-chave inicializado.")
    }

    fun acceptAudio(samples: FloatArray) {
        stream.acceptWaveform(
            samples = samples,
            sampleRate = SAMPLE_RATE
        )

        while (spotter.isReady(stream)) {
            spotter.decode(stream)
        }
    }

    fun detectedKeyword(): String {
        return spotter.getResult(stream).keyword
    }

    fun reset() {
        spotter.reset(stream)
    }

    fun release() {
        stream.release()
        spotter.release()
    }
}
