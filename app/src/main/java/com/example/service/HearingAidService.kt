package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.AudioDspEngine
import com.example.data.HearingAidSettings
import com.example.data.HearingDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HearingAidService : Service() {

    private val binder = LocalBinder()
    lateinit var dspEngine: AudioDspEngine
    private val scope = CoroutineScope(Dispatchers.Main)
    private var dbJob: Job? = null

    companion object {
        const val CHANNEL_ID = "hearing_aid_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        const val ACTION_TOGGLE = "ACTION_TOGGLE"

        fun startService(context: Context) {
            val intent = Intent(context, HearingAidService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, HearingAidService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    inner class LocalBinder : Binder() {
        fun getService(): HearingAidService = this@HearingAidService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        dspEngine = AudioDspEngine(this)
        createNotificationChannel()

        val db = HearingDatabase.getDatabase(this)
        dbJob = scope.launch {
            db.hearingAidDao().getSettingsFlow().collectLatest { settings ->
                if (settings != null) {
                    dspEngine.settings = settings
                    if (settings.isEnabled && !dspEngine.isRunning.value) {
                        dspEngine.start()
                        updateNotification(true)
                    } else if (!settings.isEnabled && dspEngine.isRunning.value) {
                        dspEngine.stop()
                        updateNotification(false)
                    }
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                startForegroundNotification()
                dspEngine.start()
                updateNotification(true)
            }
            ACTION_STOP -> {
                dspEngine.stop()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            ACTION_TOGGLE -> {
                if (dspEngine.isRunning.value) {
                    dspEngine.stop()
                    updateNotification(false)
                } else {
                    dspEngine.start()
                    updateNotification(true)
                }
            }
        }
        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "AcuHear Active Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows live hearing aid processing status and volume control"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun startForegroundNotification() {
        val notification = buildNotification(isActive = true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification(isActive: Boolean) {
        val notification = buildNotification(isActive)
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun buildNotification(isActive: Boolean): Notification {
        val activityIntent = Intent(this, MainActivity::class.java)
        val pendingActivityIntent = PendingIntent.getActivity(
            this,
            0,
            activityIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val toggleIntent = Intent(this, HearingAidService::class.java).apply {
            action = ACTION_TOGGLE
        }
        val pendingToggleIntent = PendingIntent.getService(
            this,
            1,
            toggleIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val statusText = if (isActive) {
            "Active • ANC & AI Voice Cancellation Enabled"
        } else {
            "Paused • Tap to resume hearing aid"
        }

        val toggleActionText = if (isActive) "Pause" else "Resume"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("AcuHear Hearing Aid")
            .setContentText(statusText)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingActivityIntent)
            .setOngoing(isActive)
            .addAction(
                android.R.drawable.ic_media_play,
                toggleActionText,
                pendingToggleIntent
            )
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        dbJob?.cancel()
        dspEngine.stop()
    }
}
