package com.justtime.app.widget

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.justtime.app.R
import com.justtime.app.data.JustTimePreferences
import com.justtime.app.data.JustTimeSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TimerWidgetService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickJob: Job? = null
    @Volatile
    private var cachedSettings: JustTimeSettings? = null
    @Volatile
    private var isScreenInteractive: Boolean = true

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    isScreenInteractive = false
                    tickJob?.cancel()
                }
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> {
                    isScreenInteractive = true
                    startTickingIfNeeded()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        startInForeground()

        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        isScreenInteractive = pm.isInteractive

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(screenReceiver, filter)
        }

        serviceScope.launch {
            JustTimePreferences.observe(applicationContext).collectLatest { settings ->
                cachedSettings = settings
                JustTimeWidgetProvider.updateAllWidgetsNow(applicationContext, settings)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!JustTimeWidgetProvider.hasActiveWidgets(applicationContext)) {
            stopSelf()
            return START_NOT_STICKY
        }
        startTickingIfNeeded()
        return START_STICKY
    }

    private fun startTickingIfNeeded() {
        if (!isScreenInteractive) return
        if (tickJob?.isActive == true) return

        tickJob = serviceScope.launch {
            while (isActive && isScreenInteractive) {
                if (!JustTimeWidgetProvider.hasActiveWidgets(applicationContext)) {
                    stopSelf()
                    break
                }
                val settings = cachedSettings ?: JustTimePreferences.getSnapshot(applicationContext).also {
                    cachedSettings = it
                }
                JustTimeWidgetProvider.updateAllWidgetsNow(applicationContext, settings)

                val now = System.currentTimeMillis()
                val delayMs = 1_000L - (now % 1_000L)
                delay(delayMs.coerceAtLeast(50L))
            }
        }
    }

    private fun startInForeground() {
        val channelId = "justtime_widget_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setContentTitle(getString(R.string.notification_title))
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setSilent(true)
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(screenReceiver)
        } catch (_: IllegalArgumentException) {
        }
        tickJob?.cancel()
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val NOTIFICATION_ID = 1001
    }
}
