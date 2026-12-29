package com.pacer.app.service

import com.pacer.app.data.model.PomodoroPresets
import com.pacer.app.data.model.TimerPreset

data class SessionCompletionEvent(
    val completedPhase: TimerPhase,
    val creditedFocusMinutes: Int?,
    val preset: TimerPreset
)

class PomodoroTimerEngine(
    initialPreset: TimerPreset = PomodoroPresets.CLASSIC,
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) {
    var state: PomodoroTimerState = initialStateFor(initialPreset)
        private set

    private var endTimeMillis: Long? = null
    private var activeSessionFocusMinutes: Int = initialPreset.focusMinutes

    fun applyPreset(preset: TimerPreset): PomodoroTimerState {
        state = if (state.status == TimerStatus.IDLE) {
            val duration = phaseDurationMillis(state.phase, preset)
            activeSessionFocusMinutes = preset.focusMinutes
            state.copy(
                preset = preset,
                totalMillis = duration,
                remainingMillis = duration
            )
        } else {
            state.copy(preset = preset)
        }
        return state
    }

    fun startOrResume(): PomodoroTimerState {
        when (state.status) {
            TimerStatus.RUNNING -> return state
            TimerStatus.IDLE -> {
                if (state.phase == TimerPhase.FOCUS) {
                    activeSessionFocusMinutes = state.preset.focusMinutes
                }
                endTimeMillis = clockMillis() + state.remainingMillis
                state = state.copy(
                    status = TimerStatus.RUNNING,
                    lastCompletedPhase = null,
                    sessionNonce = state.sessionNonce + 1L
                )
            }
            TimerStatus.PAUSED -> {
                endTimeMillis = clockMillis() + state.remainingMillis
                state = state.copy(status = TimerStatus.RUNNING)
            }
        }
        return state
    }

    fun pause(): PomodoroTimerState {
        if (state.status != TimerStatus.RUNNING) return state

        val remaining = ((endTimeMillis ?: clockMillis()) - clockMillis()).coerceAtLeast(0L)
        endTimeMillis = null
        state = state.copy(
            status = TimerStatus.PAUSED,
            remainingMillis = remaining
        )
        return state
    }

    fun reset(): PomodoroTimerState {
        endTimeMillis = null
        val duration = phaseDurationMillis(state.phase, state.preset)
        if (state.phase == TimerPhase.FOCUS) {
            activeSessionFocusMinutes = state.preset.focusMinutes
        }
        state = state.copy(
            status = TimerStatus.IDLE,
            totalMillis = duration,
            remainingMillis = duration,
            lastCompletedPhase = null
        )
        return state
    }

    fun switchPhase(targetPhase: TimerPhase): PomodoroTimerState {
        endTimeMillis = null
        val duration = phaseDurationMillis(targetPhase, state.preset)
        if (targetPhase == TimerPhase.FOCUS) {
            activeSessionFocusMinutes = state.preset.focusMinutes
        }
        state = state.copy(
            phase = targetPhase,
            status = TimerStatus.IDLE,
            totalMillis = duration,
            remainingMillis = duration,
            lastCompletedPhase = null
        )
        return state
    }

    fun tick(autoStartNextPhase: Boolean = false): Pair<PomodoroTimerState, SessionCompletionEvent?> {
        if (state.status != TimerStatus.RUNNING) {
            return state to null
        }

        val remaining = ((endTimeMillis ?: clockMillis()) - clockMillis()).coerceAtLeast(0L)
        if (remaining > 0L) {
            state = state.copy(remainingMillis = remaining)
            return state to null
        }

        val now = clockMillis()
        return if (state.phase == TimerPhase.FOCUS) {
            val event = SessionCompletionEvent(
                completedPhase = TimerPhase.FOCUS,
                creditedFocusMinutes = activeSessionFocusMinutes,
                preset = state.preset
            )
            val breakDuration = phaseDurationMillis(TimerPhase.BREAK, state.preset)
            endTimeMillis = if (autoStartNextPhase) now + breakDuration else null
            state = state.copy(
                phase = TimerPhase.BREAK,
                status = if (autoStartNextPhase) TimerStatus.RUNNING else TimerStatus.IDLE,
                totalMillis = breakDuration,
                remainingMillis = breakDuration,
                completedFocusInCycle = state.completedFocusInCycle + 1,
                lastCompletedPhase = TimerPhase.FOCUS,
                sessionNonce = if (autoStartNextPhase) state.sessionNonce + 1L else state.sessionNonce
            )
            state to event
        } else {
            val event = SessionCompletionEvent(
                completedPhase = TimerPhase.BREAK,
                creditedFocusMinutes = null,
                preset = state.preset
            )
            val focusDuration = phaseDurationMillis(TimerPhase.FOCUS, state.preset)
            activeSessionFocusMinutes = state.preset.focusMinutes
            endTimeMillis = if (autoStartNextPhase) now + focusDuration else null
            state = state.copy(
                phase = TimerPhase.FOCUS,
                status = if (autoStartNextPhase) TimerStatus.RUNNING else TimerStatus.IDLE,
                totalMillis = focusDuration,
                remainingMillis = focusDuration,
                lastCompletedPhase = TimerPhase.BREAK,
                sessionNonce = if (autoStartNextPhase) state.sessionNonce + 1L else state.sessionNonce
            )
            state to event
        }
    }

    companion object {
        private const val MILLIS_PER_MINUTE = 60_000L

        private fun initialStateFor(preset: TimerPreset): PomodoroTimerState {
            val focusMillis = preset.focusMinutes * MILLIS_PER_MINUTE
            return PomodoroTimerState(
                phase = TimerPhase.FOCUS,
                status = TimerStatus.IDLE,
                preset = preset,
                totalMillis = focusMillis,
                remainingMillis = focusMillis
            )
        }

        private fun phaseDurationMillis(phase: TimerPhase, preset: TimerPreset): Long = when (phase) {
            TimerPhase.FOCUS -> preset.focusMinutes * MILLIS_PER_MINUTE
            TimerPhase.BREAK -> preset.breakMinutes * MILLIS_PER_MINUTE
        }
    }
}
