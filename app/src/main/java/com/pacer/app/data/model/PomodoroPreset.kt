package com.pacer.app.data.model

data class TimerPreset(
    val focusMinutes: Int,
    val breakMinutes: Int
) {
    init {
        require(focusMinutes in PomodoroPresets.MIN_FOCUS_MINUTES..PomodoroPresets.MAX_FOCUS_MINUTES) {
            "focusMinutes must be in ${PomodoroPresets.MIN_FOCUS_MINUTES}..${PomodoroPresets.MAX_FOCUS_MINUTES}"
        }
        require(breakMinutes in PomodoroPresets.MIN_BREAK_MINUTES..PomodoroPresets.MAX_BREAK_MINUTES) {
            "breakMinutes must be in ${PomodoroPresets.MIN_BREAK_MINUTES}..${PomodoroPresets.MAX_BREAK_MINUTES}"
        }
    }

    val label: String
        get() = "$focusMinutes / $breakMinutes min"
}

object PomodoroPresets {
    const val MIN_FOCUS_MINUTES = 1
    const val MAX_FOCUS_MINUTES = 180
    const val MIN_BREAK_MINUTES = 1
    const val MAX_BREAK_MINUTES = 60

    val SHORT = TimerPreset(focusMinutes = 15, breakMinutes = 3)
    val CLASSIC = TimerPreset(focusMinutes = 25, breakMinutes = 5)
    val DEEP = TimerPreset(focusMinutes = 50, breakMinutes = 10)

    val defaults: List<TimerPreset> = listOf(SHORT, CLASSIC, DEEP)
}
