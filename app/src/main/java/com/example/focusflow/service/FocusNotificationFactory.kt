package com.example.focusflow.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.Icon
import android.os.Build
import com.example.focusflow.MainActivity
import com.example.focusflow.R
import com.example.focusflow.model.TimerSnapshot

object FocusNotificationFactory {
    const val CHANNEL_ID = "focus_timer_live"
    const val NOTIFICATION_ID = 1606
    private const val ACCENT = 0xFFD4FF5F.toInt()

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.notification_channel_description)
            setShowBadge(false)
            enableVibration(false)
        }
        manager.createNotificationChannel(channel)
    }

    fun buildOngoingNotification(context: Context, state: TimerSnapshot): Notification {
        val progress = (state.progress * 100f).toInt().coerceIn(0, 100)
        val actionTitle = if (state.isPaused) "继续" else "暂停"
        val action = if (state.isPaused) {
            FocusTimerService.ACTION_RESUME
        } else {
            FocusTimerService.ACTION_PAUSE
        }

        val builder = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_focus)
            .setContentTitle(if (state.isPaused) "专注已暂停" else "专注进行中")
            .setContentText("${state.displayTime} · ${state.task}")
            .setContentIntent(openAppIntent(context))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_PROGRESS)
            .setColor(ACCENT)
            .setColorized(true)
            .setProgress(100, progress, false)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
            val progressStyle = Notification.ProgressStyle()
                .setStyledByProgress(true)
                .setProgress(progress)
                .addProgressSegment(
                    Notification.ProgressStyle.Segment(100).setColor(ACCENT)
                )
                .setProgressTrackerIcon(
                    Icon.createWithResource(context, R.drawable.ic_notification_focus)
                )

            builder
                .setShortCriticalText(state.displayTime)
                .setStyle(progressStyle)
                .addAction(
                    Notification.Action.Builder(
                        Icon.createWithResource(context, R.drawable.ic_notification_pause),
                        actionTitle,
                        serviceIntent(context, action)
                    ).build()
                )
                .addAction(
                    Notification.Action.Builder(
                        Icon.createWithResource(context, R.drawable.ic_notification_stop),
                        "结束",
                        serviceIntent(context, FocusTimerService.ACTION_STOP)
                    ).build()
                )
        } else {
            builder.setStyle(
                Notification.BigTextStyle()
                    .bigText("${state.displayTime} · ${state.task}\nAndroid 16 上将展示为 Live Updates")
            )
        }
        return builder.build()
    }

    fun buildCompletedNotification(context: Context, state: TimerSnapshot): Notification {
        return Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_focus)
            .setContentTitle("专注完成")
            .setContentText("${state.task} · ${state.totalSeconds / 60} 分钟")
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_STATUS)
            .setStyle(
                Notification.BigTextStyle()
                    .bigText("本次专注已经完成。打开 FocusFlow 查看今天的专注统计。")
            )
            .build()
    }

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            100,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun serviceIntent(context: Context, action: String): PendingIntent {
        val intent = Intent(context, FocusTimerService::class.java).setAction(action)
        return PendingIntent.getService(
            context,
            action.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
