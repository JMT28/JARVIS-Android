
package com.jarvis.assistant

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log

class MicrophoneService : Service() {

    companion object {
        const val ACTION_START = "com.jarvis.assistant.MIC_START"
        const val ACTION_STOP = "com.jarvis.assistant.MIC_STOP"

        private const val TAG = "MicrophoneService"
        private const val CHANNEL_ID = "jarvis_microphone"
        private const val NOTIFICATION_ID = 1001
    }

    private var wakeWordEngine: WakeWordEngine? = null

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

                        Log.i(
                            TAG,
                            "Modelo de ativação carregado com sucesso."
                        )

                        updateNotification(
                            "Modelo de ativação carregado."
                        )

                    } catch (e: Exception) {
                        Log.e(TAG, "Erro ao carregar modelo.", e)

                        updateNotification(
                            "Erro ao carregar modelo de ativação."
                        )

                    } catch (e: LinkageError) {
                        Log.e(TAG, "Erro na biblioteca nativa.", e)

                        updateNotification(
                            "Erro na biblioteca Sherpa-ONNX."
                        )
                    }
                }
            }
        }

        return START_STICKY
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

            val manager =
                getSystemService(NotificationManager::class.java)

            manager.createNotificationChannel(channel)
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
        val manager =
            getSystemService(NotificationManager::class.java)

        manager.notify(
            NOTIFICATION_ID,
            createNotification(message)
        )
    }

    override fun onDestroy() {
        wakeWordEngine?.release()
        wakeWordEngine = null

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
