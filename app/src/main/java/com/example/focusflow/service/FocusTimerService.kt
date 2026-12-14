package com.example.focusflow.service

import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.content.ContextCompat
import com.example.focusflow.data.SessionRepository
import com.example.focusflow.model.FocusSession
import com.example.focusflow.model.TimerSnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class FocusTimerService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickerJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        FocusNotificationFactory.ensureChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startSession(intent)
            ACTION_PAUSE -> pauseSession()
            ACTION_RESUME -> resumeSession()
            ACTION_STOP -> stopSession()
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        tickerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startSession(intent: Intent) {
        val durationSeconds = intent.getIntExtra(EXTRA_DURATION_SECONDS, 25 * 60)
        val task = intent.getStringExtra(EXTRA_TASK).orEmpty().ifBlank { "专注学习" }
        TimerManager.start(durationSeconds, task)
        startAsForeground(TimerManager.state.value)
        startTicker()
    }

    private fun pauseSession() {
        tickerJob?.cancel()
        TimerManager.pause()
        notifyState(TimerManager.state.value)
    }

    private fun resumeSession() {
        TimerManager.resume()
        val state = TimerManager.state.value
        if (state.isRunning) {
            notifyState(state)
            startTicker()
        }
    }

    private fun stopSession() {
        tickerJob?.cancel()
        val state = TimerManager.state.value
        saveSessionIfMeaningful(state, completed = false)
        TimerManager.stop()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = serviceScope.launch {
            while (isActive && TimerManager.state.value.isRunning) {
                delay(1_000)
                val stillRunning = TimerManager.tick()
                val state = TimerManager.state.value
                notifyState(state)
                if (!stillRunning) {
                    completeSession(state)
                    break
                }
            }
        }
    }

    private fun completeSession(state: TimerSnapshot) {
        saveSessionIfMeaningful(state.copy(remainingSeconds = 0), completed = true)
        TimerManager.stop()
        tickerJob?.cancel()

        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(
            FocusNotificationFactory.NOTIFICATION_ID,
            FocusNotificationFactory.buildCompletedNotification(this, state)
        )
        stopForeground(STOP_FOREGROUND_DETACH)
        stopSelf()
    }

    private fun saveSessionIfMeaningful(state: TimerSnapshot, completed: Boolean) {
        if (state.elapsedSeconds < 60) return
        SessionRepository.addSession(
            applicationContext,
            FocusSession(
                id = System.currentTimeMillis(),
                startedAt = state.startedAt.takeIf { it > 0 } ?: System.currentTimeMillis(),
                durationSeconds = state.elapsedSeconds,
                task = state.task,
                completed = completed
            )
        )
    }

    private fun startAsForeground(state: TimerSnapshot) {
        val notification = FocusNotificationFactory.buildOngoingNotification(this, state)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                FocusNotificationFactory.NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(FocusNotificationFactory.NOTIFICATION_ID, notification)
        }
    }

    private fun notifyState(state: TimerSnapshot) {
        if (!state.isRunning && !state.isPaused) return
        getSystemService(NotificationManager::class.java).notify(
            FocusNotificationFactory.NOTIFICATION_ID,
            FocusNotificationFactory.buildOngoingNotification(this, state)
        )
    }

    companion object {
        const val ACTION_START = "com.example.focusflow.action.START"
        const val ACTION_PAUSE = "com.example.focusflow.action.PAUSE"
        const val ACTION_RESUME = "com.example.focusflow.action.RESUME"
        const val ACTION_STOP = "com.example.focusflow.action.STOP"
        const val EXTRA_DURATION_SECONDS = "duration_seconds"
        const val EXTRA_TASK = "task"

        fun start(context: Context, durationSeconds: Int, task: String) {
            val intent = Intent(context, FocusTimerService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_DURATION_SECONDS, durationSeconds)
                putExtra(EXTRA_TASK, task)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun pause(context: Context) {
            context.startService(Intent(context, FocusTimerService::class.java).setAction(ACTION_PAUSE))
        }

        fun resume(context: Context) {
            context.startService(Intent(context, FocusTimerService::class.java).setAction(ACTION_RESUME))
        }

        fun stop(context: Context) {
            context.startService(Intent(context, FocusTimerService::class.java).setAction(ACTION_STOP))
        }
    }
}
