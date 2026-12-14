package com.example.focusflow.data

import android.content.Context
import com.example.focusflow.model.FocusSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

object SessionRepository {
    private const val PREFS_NAME = "focus_flow_sessions"
    private const val KEY_SESSIONS = "sessions"
    private const val KEY_SEEDED = "seeded_demo_data"

    private val _sessions = MutableStateFlow<List<FocusSession>>(emptyList())
    val sessions: StateFlow<List<FocusSession>> = _sessions.asStateFlow()

    @Volatile
    private var initialized = false

    fun initialize(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val stored = readSessions(prefs.getString(KEY_SESSIONS, null))
            if (stored.isEmpty() && !prefs.getBoolean(KEY_SEEDED, false)) {
                val demo = createDemoSessions()
                prefs.edit()
                    .putString(KEY_SESSIONS, writeSessions(demo))
                    .putBoolean(KEY_SEEDED, true)
                    .apply()
                _sessions.value = demo
            } else {
                _sessions.value = stored
            }
            initialized = true
        }
    }

    fun addSession(context: Context, session: FocusSession) {
        val updated = (listOf(session) + _sessions.value).distinctBy { it.id }.take(60)
        _sessions.value = updated
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_SESSIONS, writeSessions(updated)).apply()
    }

    fun clearDemoData(context: Context) {
        _sessions.value = emptyList()
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_SESSIONS, "[]")
            .putBoolean(KEY_SEEDED, true)
            .apply()
    }

    private fun createDemoSessions(): List<FocusSession> {
        val now = System.currentTimeMillis()
        val hour = 60L * 60L * 1000L
        val day = 24L * hour
        return listOf(
            FocusSession(
                id = now - 2 * hour,
                startedAt = now - 2 * hour,
                durationSeconds = 25 * 60,
                task = "数学复习",
                completed = true
            ),
            FocusSession(
                id = now - 5 * hour,
                startedAt = now - 5 * hour,
                durationSeconds = 45 * 60,
                task = "Android 项目",
                completed = true
            ),
            FocusSession(
                id = now - day - hour,
                startedAt = now - day - hour,
                durationSeconds = 25 * 60,
                task = "英语阅读",
                completed = true
            ),
            FocusSession(
                id = now - 3 * day,
                startedAt = now - 3 * day,
                durationSeconds = 25 * 60,
                task = "数据结构",
                completed = true
            ),
            FocusSession(
                id = now - 5 * day,
                startedAt = now - 5 * day,
                durationSeconds = 45 * 60,
                task = "课程设计",
                completed = true
            )
        )
    }

    private fun readSessions(raw: String?): List<FocusSession> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        FocusSession(
                            id = item.getLong("id"),
                            startedAt = item.getLong("startedAt"),
                            durationSeconds = item.getInt("durationSeconds"),
                            task = item.optString("task", "专注"),
                            completed = item.optBoolean("completed", true)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun writeSessions(sessions: List<FocusSession>): String {
        val array = JSONArray()
        sessions.forEach { session ->
            array.put(
                JSONObject()
                    .put("id", session.id)
                    .put("startedAt", session.startedAt)
                    .put("durationSeconds", session.durationSeconds)
                    .put("task", session.task)
                    .put("completed", session.completed)
            )
        }
        return array.toString()
    }
}
