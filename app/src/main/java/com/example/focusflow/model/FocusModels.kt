package com.example.focusflow.model

data class FocusSession(
    val id: Long,
    val startedAt: Long,
    val durationSeconds: Int,
    val task: String,
    val completed: Boolean
)

data class TimerSnapshot(
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val task: String = "数学复习",
    val startedAt: Long = 0L
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 0f
        else ((totalSeconds - remainingSeconds).toFloat() / totalSeconds).coerceIn(0f, 1f)

    val displayTime: String
        get() = formatTimer(remainingSeconds)

    val elapsedSeconds: Int
        get() = (totalSeconds - remainingSeconds).coerceAtLeast(0)
}

fun formatTimer(totalSeconds: Int): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    val minutes = safeSeconds / 60
    val seconds = safeSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

fun FocusSession.minutesLabel(): String = "${durationSeconds / 60} 分钟"
