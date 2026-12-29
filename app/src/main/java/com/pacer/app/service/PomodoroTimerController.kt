package com.pacer.app.service

import android.content.Context
import android.os.SystemClock
import com.pacer.app.data.preferences.PreferencesRepository
import com.pacer.app.data.preferences.UserPreferences
import com.pacer.app.data.repository.SessionRepository
import com.pacer.app.widget.PacerWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PomodoroTimerController(
    context: Context,
    private val preferencesRepository: PreferencesRepository,
    private val sessionRepository: SessionRepository,
    private val completionFeedback: CompletionFeedback
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val engine = PomodoroTimerEngine(clockMillis = { SystemClock.elapsedRealtime() })

    private val _state = MutableStateFlow(engine.state)
    val state: StateFlow<PomodoroTimerState> = _state.asStateFlow()

    private var latestPreferences = UserPreferences()
    private var tickerJob: Job? = null

    init {
        scope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                latestPreferences = prefs
                if (engine.state.status == TimerStatus.IDLE) {
                    _state.value = engine.applyPreset(prefs.activePreset)
                }
            }
        }
    }

    fun startOrResume() {
        val next = engine.startOrResume()
        _state.value = next
        startTicker()
        PomodoroService.startOrSync(appContext)
    }

    fun pause() {
        stopTicker()
        val next = engine.pause()
        _state.value = next
        if (next.status == TimerStatus.PAUSED) {
            PomodoroService.startOrSync(appContext)
        }
    }

    fun reset() {
        stopTicker()
        _state.value = engine.reset()
        PomodoroService.stop(appContext)
    }

    fun switchPhase(phase: TimerPhase) {
        stopTicker()
        _state.value = engine.switchPhase(phase)
        PomodoroService.stop(appContext)
    }

    fun selectPreset(focusMinutes: Int, breakMinutes: Int) {
        scope.launch {
            preferencesRepository.setTimerPreset(
                focusMinutes = focusMinutes,
                breakMinutes = breakMinutes
            )
        }
    }

    private fun startTicker() {
        if (tickerJob?.isActive == true) return

        tickerJob = scope.launch {
            while (isActive && engine.state.status == TimerStatus.RUNNING) {
                val (updated, event) = engine.tick(
                    autoStartNextPhase = latestPreferences.autoStartNextPhase
                )
                _state.value = updated
                if (event != null) {
                    val autoStartedNext = updated.status == TimerStatus.RUNNING
                    handleCompletion(event, autoStartedNextPhase = autoStartedNext)
                    if (!autoStartedNext) {
                        break
                    }
                }
                delay(TICK_INTERVAL_MS)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private fun handleCompletion(
        event: SessionCompletionEvent,
        autoStartedNextPhase: Boolean
    ) {
        if (!autoStartedNextPhase) {
            stopTicker()
        }

        val creditedMinutes = event.creditedFocusMinutes
        if (creditedMinutes != null) {
            scope.launch(Dispatchers.IO) {
                sessionRepository.recordCompletedFocusSession(
                    durationMinutes = creditedMinutes,
                    focusMinutesTarget = event.preset.focusMinutes,
                    breakMinutesTarget = event.preset.breakMinutes
                )
                PacerWidgetUpdater.refreshAll(appContext)
            }
        }

        completionFeedback.playCompletionFeedback(
            soundEnabled = latestPreferences.soundEnabled,
            vibrationEnabled = latestPreferences.vibrationEnabled
        )

        PomodoroService.notifyCompleted(appContext, event.completedPhase)
    }

    private companion object {
        const val TICK_INTERVAL_MS = 250L
    }
}
