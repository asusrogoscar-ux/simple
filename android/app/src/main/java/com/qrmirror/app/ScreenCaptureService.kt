package com.qrmirror.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder

class ScreenCaptureService : Service() {
    companion object {
        const val ACTION_STOP = "com.qrmirror.app.action.STOP_CAPTURE"
        const val EXTRA_RESULT_CODE = "resultCode"
        const val EXTRA_CAPTURE_DATA = "captureData"
        const val EXTRA_ROOM_CODE = "roomCode"
        private const val NOTIFICATION_ID = 21
        private const val CHANNEL_ID = "qr_mirror_capture"
    }

    private var captureEngine: ScreenCaptureEngine? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopCapture()
            return START_NOT_STICKY
        }
        createChannel()
        startForeground(NOTIFICATION_ID, notification("Préparation du partage…"))
        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        val roomCode = intent?.getStringExtra(EXTRA_ROOM_CODE)?.trim().orEmpty()
        val data = if (Build.VERSION.SDK_INT >= 33) {
            intent?.getParcelableExtra(EXTRA_CAPTURE_DATA, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent?.getParcelableExtra(EXTRA_CAPTURE_DATA)
        }
        if (roomCode.length < 24 || data == null) {
            updateNotification("Code de salle invalide ou autorisation absente.")
            stopSelf()
            return START_NOT_STICKY
        }
        if (captureEngine == null) {
            try {
                captureEngine = ScreenCaptureEngine(applicationContext, data, roomCode, { stopCapture() }, { message -> updateNotification(message) }).also { it.start() }
                updateNotification("Capture autorisée — initialisation de la connexion vidéo…")
            } catch (error: Exception) {
                captureEngine?.stop()
                captureEngine = null
                updateNotification("Erreur de capture : " + (error.message ?: "inconnue"))
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun stopCapture() {
        val engine = captureEngine
        captureEngine = null
        engine?.stop()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        captureEngine?.stop()
        captureEngine = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Partage d'écran QR Mirror", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun updateNotification(message: String) {
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification(message))
    }

    private fun notification(message: String): Notification {
        val stopIntent = Intent(this, ScreenCaptureService::class.java).apply { action = ACTION_STOP }
        val stopPendingIntent = PendingIntent.getService(this, 22, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(this, CHANNEL_ID) else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder.setContentTitle("QR Mirror")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .addAction(Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(this, android.R.drawable.ic_media_pause), "Arrêter", stopPendingIntent).build())
            .setOngoing(true)
            .build()
    }
}
