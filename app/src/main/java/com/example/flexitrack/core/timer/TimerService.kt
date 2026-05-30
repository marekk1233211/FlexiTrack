package com.example.flexitrack.core.timer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.flexitrack.MainActivity
import com.example.flexitrack.R
import com.example.flexitrack.domain.usecase.LogTimerSessionUseCase
import com.example.flexitrack.ui.components.TimerUiState
import com.example.flexitrack.ui.components.formatDuration
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

@AndroidEntryPoint
class TimerService : Service() {

    @Inject lateinit var timerSessionStore: TimerSessionStore

    @Inject lateinit var logTimerSessionUseCase: LogTimerSessionUseCase

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var tickJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> serviceScope.launch { pauseSession() }
            ACTION_STOP -> serviceScope.launch { stopSession() }
            else -> serviceScope.launch { refreshForeground() }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        tickJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    private suspend fun refreshForeground() {
        val session = timerSessionStore.get()
        if (session == null || session.timerState == TimerUiState.IDLE) {
            stopForegroundAndSelf()
            return
        }
        val notification = buildNotification(session)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            @Suppress("DEPRECATION")
            startForeground(NOTIFICATION_ID, notification)
        }
        restartTicker()
    }

    private suspend fun pauseSession() {
        val session = timerSessionStore.get() ?: return stopForegroundAndSelf()
        if (session.timerState != TimerUiState.RUNNING) return refreshForeground()

        val now = System.currentTimeMillis()
        timerSessionStore.save(
            session.copy(
                timerState = TimerUiState.PAUSED,
                accumulatedSeconds = session.elapsedSeconds(now),
                segmentStartMillis = null,
            ),
        )
        refreshForeground()
    }

    private suspend fun stopSession() {
        val session = timerSessionStore.get()
        if (session != null) {
            val elapsed = session.elapsedSeconds().toDouble()
            if (elapsed > 0.0) {
                val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
                runCatching {
                    logTimerSessionUseCase(
                        goalId = session.goalId,
                        date = today,
                        seconds = elapsed,
                    )
                }
            }
        }
        timerSessionStore.clear()
        stopForegroundAndSelf()
    }

    private fun restartTicker() {
        tickJob?.cancel()
        tickJob = serviceScope.launch {
            while (isActive) {
                val session = timerSessionStore.get()
                if (session?.timerState != TimerUiState.RUNNING) break
                val manager = getSystemService(NotificationManager::class.java)
                manager.notify(NOTIFICATION_ID, buildNotification(session))
                delay(1_000L)
            }
        }
    }

    private fun stopForegroundAndSelf() {
        tickJob?.cancel()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    private fun buildNotification(session: PersistedTimerSession): Notification {
        val elapsedLabel = formatDuration(session.elapsedSeconds())
        val contentText = when (session.timerState) {
            TimerUiState.RUNNING -> getString(R.string.timer_notification_running, elapsedLabel)
            TimerUiState.PAUSED -> getString(R.string.timer_notification_paused, elapsedLabel)
            TimerUiState.IDLE -> getString(R.string.timer_notification_idle)
        }

        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val pauseIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, TimerService::class.java).setAction(ACTION_PAUSE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val stopIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, TimerService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(session.goalName)
            .setContentText(contentText)
            .setContentIntent(openAppIntent)
            .setOngoing(session.timerState == TimerUiState.RUNNING)
            .setOnlyAlertOnce(true)

        if (session.timerState == TimerUiState.RUNNING) {
            builder.addAction(
                android.R.drawable.ic_media_pause,
                getString(R.string.timer_action_pause),
                pauseIntent,
            )
        }

        return builder
            .addAction(
                android.R.drawable.ic_delete,
                getString(R.string.timer_action_stop),
                stopIntent,
            )
            .build()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.timer_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.timer_channel_description)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "flexitrack_timer"
        private const val NOTIFICATION_ID = 1001

        private const val ACTION_SYNC = "com.example.flexitrack.timer.SYNC"
        private const val ACTION_PAUSE = "com.example.flexitrack.timer.PAUSE"
        private const val ACTION_STOP = "com.example.flexitrack.timer.STOP"

        fun start(context: Context) {
            val intent = Intent(context, TimerService::class.java).setAction(ACTION_SYNC)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun sync(context: Context) = start(context)

        fun stop(context: Context) {
            val intent = Intent(context, TimerService::class.java).setAction(ACTION_STOP)
            context.startService(intent)
        }
    }
}
