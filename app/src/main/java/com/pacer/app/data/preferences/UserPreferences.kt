package com.pacer.app.data.preferences

import com.pacer.app.data.model.AppTheme
import com.pacer.app.data.model.CompletionSoundMode
import com.pacer.app.data.model.PomodoroPresets
import com.pacer.app.data.model.QuoteAuthorFilter
import com.pacer.app.data.model.CustomThemeConfig
import com.pacer.app.data.model.TimerPreset

data class UserPreferences(
    val selectedTheme: AppTheme = AppTheme.PAPER,
    val onboardingCompleted: Boolean = false,
    val focusMinutes: Int = PomodoroPresets.CLASSIC.focusMinutes,
    val breakMinutes: Int = PomodoroPresets.CLASSIC.breakMinutes,
    val completionSoundMode: CompletionSoundMode = CompletionSoundMode.GONG,
    val vibrationEnabled: Boolean = true,
    val autoStartNextPhase: Boolean = false,
    val quoteAuthorFilter: QuoteAuthorFilter = QuoteAuthorFilter.ALL,
    val customTheme: CustomThemeConfig = CustomThemeConfig(selectedTheme)
) {
    val activePreset: TimerPreset
        get() = TimerPreset(
            focusMinutes = focusMinutes,
            breakMinutes = breakMinutes
        )
}
