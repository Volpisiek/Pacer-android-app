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

    @Test
    fun manualPhaseTransitionSwitchesPhaseAndWaitsInIdle() {
        val engine = newEngine(PomodoroPresets.CLASSIC)
        engine.startOrResume()

        nowMillis += 25 * 60_000L
        val (afterFocus, focusEvent) = engine.tick(autoStartNextPhase = false)
        assertEquals(TimerPhase.FOCUS, focusEvent?.completedPhase)
        assertEquals(25, focusEvent?.creditedFocusMinutes)
        assertEquals(TimerPhase.BREAK, afterFocus.phase)
        assertEquals(TimerStatus.IDLE, afterFocus.status)
        assertEquals(5 * 60_000L, afterFocus.remainingMillis)

        // While idle, advancing the clock must not drain break time
        nowMillis += 10 * 60_000L
        val (stillIdle, noEvent) = engine.tick(autoStartNextPhase = false)
        assertNull(noEvent)
        assertEquals(5 * 60_000L, stillIdle.remainingMillis)

        // Manually start break and complete it back to Focus with preset preserved
        engine.startOrResume()
        nowMillis += 5 * 60_000L
        val (afterBreak, breakEvent) = engine.tick(autoStartNextPhase = false)
        assertEquals(TimerPhase.BREAK, breakEvent?.completedPhase)
        assertNull(breakEvent?.creditedFocusMinutes)
        assertEquals(TimerPhase.FOCUS, afterBreak.phase)
        assertEquals(TimerStatus.IDLE, afterBreak.status)
        assertEquals(PomodoroPresets.CLASSIC, afterBreak.preset)
        assertEquals(25 * 60_000L, afterBreak.remainingMillis)
    }

    @Test
    fun autoStartNextPhaseCyclesFocusBreakFocusContinuously() {
        val engine = newEngine(PomodoroPresets.CLASSIC)
        engine.startOrResume()

        // Focus completes -> immediately enters running Break
        nowMillis += 25 * 60_000L
        val (breakRunning, focusEvent1) = engine.tick(autoStartNextPhase = true)
        assertEquals(TimerPhase.FOCUS, focusEvent1?.completedPhase)
        assertEquals(25, focusEvent1?.creditedFocusMinutes)
        assertEquals(TimerPhase.BREAK, breakRunning.phase)
        assertEquals(TimerStatus.RUNNING, breakRunning.status)
        assertEquals(5 * 60_000L, breakRunning.remainingMillis)

        // Break completes -> immediately enters running Focus with same preset
        nowMillis += 5 * 60_000L
        val (focusRunning, breakEvent) = engine.tick(autoStartNextPhase = true)
        assertEquals(TimerPhase.BREAK, breakEvent?.completedPhase)
        assertNull(breakEvent?.creditedFocusMinutes)
        assertEquals(TimerPhase.FOCUS, focusRunning.phase)
        assertEquals(TimerStatus.RUNNING, focusRunning.status)
        assertEquals(PomodoroPresets.CLASSIC, focusRunning.preset)
        assertEquals(25 * 60_000L, focusRunning.remainingMillis)

        // Second Focus completes -> credits again and increments cycle counter
        nowMillis += 25 * 60_000L
        val (secondBreak, focusEvent2) = engine.tick(autoStartNextPhase = true)
        assertEquals(TimerPhase.FOCUS, focusEvent2?.completedPhase)
        assertEquals(25, focusEvent2?.creditedFocusMinutes)
        assertEquals(TimerPhase.BREAK, secondBreak.phase)
        assertEquals(TimerStatus.RUNNING, secondBreak.status)
        assertEquals(2, secondBreak.completedFocusInCycle)
    }

    @Test
    fun sessionNonceIncrementsOnNewSessionsOnly() {
        val engine = newEngine(PomodoroPresets.CLASSIC)
        assertEquals(0L, engine.state.sessionNonce)

        engine.startOrResume()
        assertEquals(1L, engine.state.sessionNonce)

        // Pause and resume must keep the same session nonce (same quote)
        nowMillis += 5 * 60_000L
        engine.pause()
        engine.startOrResume()
        assertEquals(1L, engine.state.sessionNonce)

        // Completing focus with autoStartNextPhase starts a new session immediately
        nowMillis += 20 * 60_000L
        val (nextPhase, _) = engine.tick(autoStartNextPhase = true)
        assertEquals(TimerPhase.BREAK, nextPhase.phase)
        assertEquals(2L, nextPhase.sessionNonce)
    }
}
