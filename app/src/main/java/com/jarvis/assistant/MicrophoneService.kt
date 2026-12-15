
package com.jarvis.assistant

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import android.util.Log
import kotlin.concurrent.thread

class MicrophoneService : Service() {

    companion object {
        const val ACTION_START = "com.jarvis.assistant.MIC_START"
        const val ACTION_STOP = "com.jarvis.assistant.MIC_STOP"

        private const val TAG = "MicrophoneService"
        private const val CHANNEL_ID = "jarvis_microphone"
        private const val NOTIFICATION_ID = 1001
        private const val SAMPLE_RATE = 16000
        private const val COMMAND_DURATION_SECONDS = 5
    }

    private var wakeWordEngine: WakeWordEngine? = null
    private var speechRecognizer: SpeechRecognizer? = null

    private var audioRecord: AudioRecord? = null
    private var recordingThread: Thread? = null

    @Volatile
    private var isListening = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_STOP -> {
                stopListening()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }

            ACTION_START -> {
                startForeground(
                    NOTIFICATION_ID,
                    createNotification("Preparando reconhecimento..."),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                )

                if (wakeWordEngine == null) {
                    try {
                        wakeWordEngine = WakeWordEngine(applicationContext)
                        Log.i(TAG, "Modelo de palavra-chave carregado.")

                    } catch (e: Exception) {
                        Log.e(TAG, "Erro ao carregar modelo.", e)
                        updateNotification("Erro ao carregar modelo.")
                        return START_NOT_STICKY

                    } catch (e: LinkageError) {
                        Log.e(TAG, "Erro na biblioteca nativa.", e)
                        updateNotification("Erro na biblioteca Sherpa.")
                        return START_NOT_STICKY
                    }
                }

                if (!isListening) {
                    startListening()
                }
            }
        }

        return START_STICKY
    }

    private fun startListening() {
        try {
            val minBufferSize = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )

            if (minBufferSize <= 0) {
                throw IllegalStateException(
                    "Tamanho de buffer inválido: $minBufferSize"
                )
            }

            val recorder = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBufferSize * 2
            )

            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                recorder.release()
                throw IllegalStateException("Microfone não inicializado.")
            }

            audioRecord = recorder
            recorder.startRecording()

            isListening = true

            updateNotification("Aguardando palavra JARVIS...")

            VoiceDiagnostic.updateStatus("Aguardando palavra JARVIS...")

            recordingThread = thread(
                start = true,
                name = "JarvisWakeWord"
            ) {
                processAudio(recorder)
            }

            Log.i(TAG, "Captura de áudio iniciada.")

        } catch (e: Exception) {
            isListening = false
            Log.e(TAG, "Erro ao iniciar microfone.", e)
            updateNotification("Erro ao iniciar microfone.")
        }
    }

    private fun processAudio(recorder: AudioRecord) {
        val buffer = ShortArray(1600)

        try {
            while (isListening) {

                val read = recorder.read(
                    buffer,
                    0,
                    buffer.size
                )

                if (read > 0) {
                    val samples = FloatArray(read) {
                        buffer[it] / 32768.0f
                    }

                    wakeWordEngine?.acceptAudio(samples)

                    val keyword =
                        wakeWordEngine?.detectedKeyword().orEmpty()

                    if (keyword.isNotBlank()) {

                        Log.i(TAG, "PALAVRA DETECTADA: $keyword")

                        wakeWordEngine?.reset()

                        updateNotification("JARVIS detectado! Fale agora.")

                        VoiceDiagnostic.updateStatus("JARVIS detectado! Capturando sua fala...")

                        val commandAudio =
                            captureCommandAudio(recorder)

                        if (commandAudio == null) {
                            continue
                        }

                        try {
                            updateNotification("Transcrevendo fala...")

                            VoiceDiagnostic.updateStatus("Transcrevendo fala com Whisper...")

                            val recognizer = speechRecognizer
                                ?: WhisperModelManager(
                                    applicationContext
                                ).createRecognizer().also {
                                    speechRecognizer = it
                                }

                            val transcription =
                                recognizer.transcribe(commandAudio)

                            Log.i(
                                TAG,
                                "TRANSCRIÇÃO WHISPER: $transcription"
                            )

                            VoiceDiagnostic.updateTranscription(transcription)
VoiceDiagnostic.updateStatus("Fala reconhecida!")

if (transcription.isNotBlank()) {
    VoiceCommandBus.send(transcription)

    Log.i(
        TAG,
        "COMANDO ENVIADO PARA O JARVIS: $transcription"
    )
}

                            updateNotification(
                                if (transcription.isNotBlank()) {
                                    "Fala reconhecida!"
                                } else {
                                    "Nenhuma fala reconhecida."
                                }
                            )

                        } catch (e: Exception) {
                            Log.e(
                                TAG,
                                "Erro na transcrição Whisper.",
                                e
                            )
                            updateNotification("Erro no Whisper.")

                        } catch (e: LinkageError) {
                            Log.e(
                                TAG,
                                "Erro na biblioteca nativa do Whisper.",
                                e
                            )
                            updateNotification("Erro na biblioteca Whisper.")
                        }

                        wakeWordEngine?.reset()
                        updateNotification("Aguardando palavra JARVIS...")

                        VoiceDiagnostic.updateStatus("Aguardando palavra JARVIS...")
                    }

                } else if (read < 0) {
                    Log.e(TAG, "Erro na leitura do áudio: $read")
                    break
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "Erro durante captura de áudio.", e)

        } finally {
            isListening = false

            try {
                recorder.stop()
            } catch (_: Exception) {
            }

            recorder.release()

            if (audioRecord === recorder) {
                audioRecord = null
            }

            Log.i(TAG, "Captura de áudio encerrada.")
        }
    }

    
private fun captureCommandAudio(
    recorder: AudioRecord
): FloatArray? {

    val buffer = ShortArray(1600)
    val capturedAudio = ArrayList<Float>()

    val silenceThreshold = 0.012f
    val silenceDuration = 1200L
    val startTimeout = 5000L
    val maxDuration = 15000L

    val startTime = System.currentTimeMillis()

    var speechStarted = false
    var lastSpeechTime = 0L

    Log.i(TAG, "Aguardando início da fala.")

    VoiceDiagnostic.updateStatus(
        "Aguardando você começar a falar..."
    )

    while (isListening) {

        val read = recorder.read(
            buffer,
            0,
            buffer.size
        )

        if (read <= 0) {
            if (read < 0) {
                Log.e(TAG, "Erro na captura: $read")
                return null
            }
            continue
        }

        var sumSquares = 0.0

        for (i in 0 until read) {
            val sample = buffer[i] / 32768.0f
            sumSquares += sample * sample
        }

        val rms = kotlin.math.sqrt(
            sumSquares / read
        ).toFloat()

        val currentTime = System.currentTimeMillis()

        if (rms >= silenceThreshold) {

            if (!speechStarted) {
                speechStarted = true

                Log.i(TAG, "Início da fala detectado.")

                VoiceDiagnostic.updateStatus(
                    "Ouvindo seu comando..."
                )

                updateNotification("Ouvindo seu comando...")
            }

            lastSpeechTime = currentTime
        }

        if (speechStarted) {

            for (i in 0 until read) {
                capturedAudio.add(
                    buffer[i] / 32768.0f
                )
            }

            val elapsed = currentTime - startTime
            val silence = currentTime - lastSpeechTime

            if (silence >= silenceDuration) {
                Log.i(TAG, "Fim da fala detectado.")
                break
            }

            if (elapsed >= maxDuration) {
                Log.i(TAG, "Limite de duração atingido.")
                break
            }

        } else if (currentTime - startTime >= startTimeout) {

            Log.i(TAG, "Nenhuma fala detectada.")
            VoiceDiagnostic.updateStatus(
                "Nenhuma fala detectada. Aguardando JARVIS..."
            )

            return null
        }
    }

    if (!isListening || capturedAudio.isEmpty()) {
        return null
    }

    Log.i(
        TAG,
        "Captura concluída: ${capturedAudio.size} amostras."
    )

    return capturedAudio.toFloatArray()
}

    

    private fun stopListening() {
        isListening = false

        try {
            audioRecord?.stop()
        } catch (_: Exception) {
        }

        recordingThread?.join(1000)
        recordingThread = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Microfone do JARVIS",
                NotificationManager.IMPORTANCE_LOW
            )

            channel.description =
                "Serviço de reconhecimento de palavra de ativação."

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    private fun createNotification(message: String): Notification {
        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("JARVIS ativo")
            .setContentText(message)
            .setSmallIcon(R.drawable.jarvis_logo)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(message: String) {
        getSystemService(NotificationManager::class.java).notify(
            NOTIFICATION_ID,
            createNotification(message)
        )
    }

    override fun onDestroy() {
        stopListening()

        speechRecognizer?.release()
        speechRecognizer = null

        wakeWordEngine?.release()
        wakeWordEngine = null

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
