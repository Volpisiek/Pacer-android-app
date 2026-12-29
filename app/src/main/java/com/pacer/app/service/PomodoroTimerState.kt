package com.pacer.app.service

import com.pacer.app.data.model.PomodoroPresets
import com.pacer.app.data.model.TimerPreset
import java.util.Locale

enum class TimerPhase {
    FOCUS,
    BREAK
}

enum class TimerStatus {
    IDLE,
    RUNNING,
    PAUSED
}

data class PomodoroTimerState(
    val phase: TimerPhase = TimerPhase.FOCUS,
    val status: TimerStatus = TimerStatus.IDLE,
    val preset: TimerPreset = PomodoroPresets.CLASSIC,
    val totalMillis: Long = PomodoroPresets.CLASSIC.focusMinutes * 60_000L,
    val remainingMillis: Long = PomodoroPresets.CLASSIC.focusMinutes * 60_000L,
    val completedFocusInCycle: Int = 0,
    val lastCompletedPhase: TimerPhase? = null,
    val sessionNonce: Long = 0L
) {
    val formattedRemaining: String
        get() {
            val totalSeconds = ((remainingMillis + 999L) / 1000L).coerceAtLeast(0L)
            val minutes = totalSeconds / 60L
            val seconds = totalSeconds % 60L
            return String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }

    val progress: Float
        get() = (1f - remainingMillis.toFloat() / totalMillis.coerceAtLeast(1L).toFloat())
            .coerceIn(0f, 1f)

    val isActive: Boolean
        get() = status == TimerStatus.RUNNING || status == TimerStatus.PAUSED
}
