package com.pacer.app.data.preferences

import com.pacer.app.data.model.AppTheme
import com.pacer.app.data.model.PomodoroPresets
import com.pacer.app.data.model.TimerPreset

data class UserPreferences(
    val selectedTheme: AppTheme = AppTheme.PAPER,
    val onboardingCompleted: Boolean = false,
    val focusMinutes: Int = PomodoroPresets.CLASSIC.focusMinutes,
    val breakMinutes: Int = PomodoroPresets.CLASSIC.breakMinutes,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val autoStartNextPhase: Boolean = false
) {
    val activePreset: TimerPreset
        get() = TimerPreset(
            focusMinutes = focusMinutes,
            breakMinutes = breakMinutes
        )
}
