package com.pacer.app.service

import com.pacer.app.data.model.PomodoroPresets
import com.pacer.app.data.model.TimerPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PomodoroTimerEngineTest {
    private var nowMillis = 0L

    private fun newEngine(preset: TimerPreset = PomodoroPresets.CLASSIC): PomodoroTimerEngine =
        PomodoroTimerEngine(
            initialPreset = preset,
            clockMillis = { nowMillis }
        )

    @Test
    fun pauseAndResumeCreditsFullFocusSessionOnCompletion() {
        val engine = newEngine(PomodoroPresets.CLASSIC)

        engine.startOrResume()
        assertEquals(TimerStatus.RUNNING, engine.state.status)

        // Advance 12 minutes and pause
        nowMillis += 12 * 60_000L
        val paused = engine.pause()
        assertEquals(TimerStatus.PAUSED, paused.status)
        assertEquals(13 * 60_000L, paused.remainingMillis)

        // Wait 30 minutes while paused — remaining time must stay frozen
        nowMillis += 30 * 60_000L
        val (_, eventWhilePaused) = engine.tick()
        assertNull(eventWhilePaused)
        assertEquals(13 * 60_000L, engine.state.remainingMillis)

        // Resume and finish remaining 13 minutes
        engine.startOrResume()
        nowMillis += 13 * 60_000L
        val (completedState, completionEvent) = engine.tick()

        assertNotNull(completionEvent)
        assertEquals(TimerPhase.FOCUS, completionEvent?.completedPhase)
        assertEquals(25, completionEvent?.creditedFocusMinutes)
        assertEquals(TimerPhase.BREAK, completedState.phase)
        assertEquals(TimerStatus.IDLE, completedState.status)
        assertEquals(5 * 60_000L, completedState.remainingMillis)
        assertEquals(1, completedState.completedFocusInCycle)
    }

    @Test
    fun completingBreakReturnsToFocusWithoutCreditingFocusMinutes() {
        val engine = newEngine(PomodoroPresets.CLASSIC)
        engine.switchPhase(TimerPhase.BREAK)

        engine.startOrResume()
        nowMillis += 5 * 60_000L
        val (state, event) = engine.tick()

        assertNotNull(event)
        assertEquals(TimerPhase.BREAK, event?.completedPhase)
        assertNull(event?.creditedFocusMinutes)
        assertEquals(TimerPhase.FOCUS, state.phase)
        assertEquals(TimerStatus.IDLE, state.status)
        assertEquals(25 * 60_000L, state.remainingMillis)
    }

    @Test
    fun resetRestoresFullDurationWithoutCreditingSession() {
        val engine = newEngine(PomodoroPresets.CLASSIC)
        engine.startOrResume()
        nowMillis += 10 * 60_000L
        engine.tick()

        val resetState = engine.reset()
        assertEquals(TimerStatus.IDLE, resetState.status)
        assertEquals(TimerPhase.FOCUS, resetState.phase)
        assertEquals(25 * 60_000L, resetState.remainingMillis)
        assertEquals(0, resetState.completedFocusInCycle)
        assertNull(resetState.lastCompletedPhase)
    }

    @Test
    fun applyPresetUpdatesRemainingTimeWhenIdle() {
        val engine = newEngine(PomodoroPresets.CLASSIC)

        engine.applyPreset(PomodoroPresets.SHORT)
        assertEquals(15 * 60_000L, engine.state.remainingMillis)

        engine.applyPreset(PomodoroPresets.DEEP)
        assertEquals(50 * 60_000L, engine.state.remainingMillis)

        val custom = TimerPreset(focusMinutes = 40, breakMinutes = 8)
        engine.applyPreset(custom)
        assertEquals(40 * 60_000L, engine.state.remainingMillis)
        assertEquals(custom, engine.state.preset)
    }

    @Test
    fun formattedRemainingUsesCeilingSeconds() {
        val base = PomodoroTimerState(totalMillis = 25 * 60_000L)
        assertEquals("25:00", base.copy(remainingMillis = 25 * 60_000L).formattedRemaining)
        assertEquals("24:59", base.copy(remainingMillis = 24 * 60_000L + 58_001L).formattedRemaining)
        assertEquals("00:01", base.copy(remainingMillis = 1L).formattedRemaining)
        assertEquals("00:00", base.copy(remainingMillis = 0L).formattedRemaining)
    }
}
