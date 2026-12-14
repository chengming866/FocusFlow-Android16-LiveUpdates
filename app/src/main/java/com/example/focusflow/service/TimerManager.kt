package com.example.focusflow.service

import com.example.focusflow.model.TimerSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object TimerManager {
    private val _state = MutableStateFlow(TimerSnapshot())
    val state: StateFlow<TimerSnapshot> = _state.asStateFlow()

    fun start(durationSeconds: Int, task: String) {
        val safeDuration = durationSeconds.coerceAtLeast(60)
        _state.value = TimerSnapshot(
            totalSeconds = safeDuration,
            remainingSeconds = safeDuration,
            isRunning = true,
            isPaused = false,
            task = task.ifBlank { "专注学习" },
            startedAt = System.currentTimeMillis()
        )
    }

    fun prepare(durationSeconds: Int, task: String) {
        if (_state.value.isRunning || _state.value.isPaused) return
        val safeDuration = durationSeconds.coerceAtLeast(60)
        _state.value = TimerSnapshot(
            totalSeconds = safeDuration,
            remainingSeconds = safeDuration,
            task = task.ifBlank { "专注学习" }
        )
    }

    fun tick(): Boolean {
        val current = _state.value
        if (!current.isRunning || current.remainingSeconds <= 0) return false
        val next = current.remainingSeconds - 1
        return if (next <= 0) {
            _state.value = current.copy(remainingSeconds = 0, isRunning = false, isPaused = false)
            false
        } else {
            _state.value = current.copy(remainingSeconds = next)
            true
        }
    }

    fun pause() {
        val current = _state.value
        if (!current.isRunning) return
        _state.value = current.copy(isRunning = false, isPaused = true)
    }

    fun resume() {
        val current = _state.value
        if (current.isPaused && current.remainingSeconds > 0) {
            _state.value = current.copy(isRunning = true, isPaused = false)
        }
    }

    fun stop() {
        val current = _state.value
        _state.value = current.copy(isRunning = false, isPaused = false)
    }
}
