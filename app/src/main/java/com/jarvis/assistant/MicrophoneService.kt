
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
    }

    private var wakeWordEngine: WakeWordEngine? = null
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

                        Log.i(TAG, "Modelo carregado.")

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

            recordingThread = thread(
                start = true,
                name = "JarvisWakeWord"
            ) {
                processAudio()
            }

            Log.i(TAG, "Captura de áudio iniciada.")

        } catch (e: Exception) {
            isListening = false
            Log.e(TAG, "Erro ao iniciar microfone.", e)
            updateNotification("Erro ao iniciar microfone.")
        }
    }

    private fun processAudio() {
        val buffer = ShortArray(1600)

        try {
            while (isListening) {
                val read = audioRecord?.read(
                    buffer,
                    0,
                    buffer.size
                ) ?: break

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

                        updateNotification("JARVIS detectado!")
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
                audioRecord?.stop()
            } catch (_: Exception) {
            }

            audioRecord?.release()
            audioRecord = null

            Log.i(TAG, "Captura de áudio encerrada.")
        }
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

        wakeWordEngine?.release()
        wakeWordEngine = null

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
