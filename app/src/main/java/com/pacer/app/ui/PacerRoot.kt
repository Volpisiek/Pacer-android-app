package com.pacer.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pacer.app.R
import com.pacer.app.data.local.entity.PomodoroSessionEntity
import com.pacer.app.data.local.entity.TaskEntity
import com.pacer.app.data.local.model.DailyActivitySummary
import com.pacer.app.data.model.AppTheme
import com.pacer.app.data.model.CustomThemeConfig
import com.pacer.app.data.model.CompletionSoundMode
import com.pacer.app.data.model.QuoteAuthorFilter
import com.pacer.app.data.preferences.UserPreferences
import com.pacer.app.data.update.AppUpdateInfo
import com.pacer.app.service.PomodoroTimerState
import com.pacer.app.service.TimerPhase
import com.pacer.app.ui.components.PacerPrimaryButton
import com.pacer.app.ui.components.PacerSectionHeader
import com.pacer.app.ui.components.ThemeSelectorList
import com.pacer.app.ui.settings.SettingsScreen
import com.pacer.app.ui.stats.StatsScreen
import com.pacer.app.ui.tasks.TasksScreen
import com.pacer.app.ui.theme.PacerTheme
import com.pacer.app.ui.timer.TimerScreen

enum class PacerTab(@StringRes val labelRes: Int) {
    TIMER(R.string.tab_timer),
    TASKS(R.string.tab_tasks),
    STATS(R.string.tab_stats),
    SETTINGS(R.string.tab_settings)
}

@Composable
fun PacerRoot(
    preferences: UserPreferences,
    timerState: PomodoroTimerState,
    tasks: List<TaskEntity>,
    todaySummary: DailyActivitySummary,
    activityRange: List<DailyActivitySummary>,
    recentSessions: List<PomodoroSessionEntity>,
    onSelectTheme: (AppTheme) -> Unit,
    onCompleteOnboarding: () -> Unit,
    onStartOrResumeTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSwitchPhase: (TimerPhase) -> Unit,
    onSelectPreset: (focusMinutes: Int, breakMinutes: Int) -> Unit,
    onAddTask: (title: String, dueDateEpochDay: Long?) -> Unit,
    onToggleTask: (taskId: Long, completed: Boolean) -> Unit,
    onDeleteTask: (taskId: Long) -> Unit,
    onSetAutoStartNextPhase: (Boolean) -> Unit,
    onSetQuoteAuthorFilter: (QuoteAuthorFilter) -> Unit,
    onSetCompletionSoundMode: (CompletionSoundMode) -> Unit,
    onSetVibrationEnabled: (Boolean) -> Unit,
    onTestFeedback: () -> Unit,
    onStopFeedback: () -> Unit,
    onCustomTheme: (CustomThemeConfig) -> Unit = {},
    onImportCalendar: () -> Unit = {},
    installedVersionName: String = "0.1.0",
    availableUpdate: AppUpdateInfo? = null,
    onDownloadUpdate: (String) -> Unit = {},
    onDismissUpdate: () -> Unit = {},
    availablePhonkClips: Int = 0
) {
    if (!preferences.onboardingCompleted) {
        OnboardingThemeScreen(
            selectedTheme = preferences.selectedTheme,
            onSelectTheme = onSelectTheme,
            onContinue = onCompleteOnboarding
        )
    } else {
        MainShell(
            preferences = preferences,
            timerState = timerState,
            tasks = tasks,
            todaySummary = todaySummary,
            activityRange = activityRange,
            recentSessions = recentSessions,
            onSelectTheme = onSelectTheme,
            onStartOrResumeTimer = onStartOrResumeTimer,
            onPauseTimer = onPauseTimer,
            onResetTimer = onResetTimer,
            onSwitchPhase = onSwitchPhase,
            onSelectPreset = onSelectPreset,
            onCustomTheme = onCustomTheme,
            onImportCalendar = onImportCalendar,
            onAddTask = onAddTask,
            onToggleTask = onToggleTask,
            onDeleteTask = onDeleteTask,
            onSetAutoStartNextPhase = onSetAutoStartNextPhase,
            onSetQuoteAuthorFilter = onSetQuoteAuthorFilter,
            onSetCompletionSoundMode = onSetCompletionSoundMode,
            onSetVibrationEnabled = onSetVibrationEnabled,
            onTestFeedback = onTestFeedback,
            onStopFeedback = onStopFeedback,
            installedVersionName = installedVersionName,
            availableUpdate = availableUpdate,
            onDownloadUpdate = onDownloadUpdate,
            onDismissUpdate = onDismissUpdate,
            availablePhonkClips = availablePhonkClips
        )
    }
}

@Composable
private fun OnboardingThemeScreen(
    selectedTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit,
    onContinue: () -> Unit
) {
    val colors = PacerTheme.colors
    val typography = PacerTheme.typography
    val tokens = PacerTheme.tokens

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            PacerSectionHeader(
                label = stringResource(R.string.brand_wordmark),
                title = stringResource(R.string.onboarding_title)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.onboarding_subtitle),
                style = typography.body,
                color = colors.textSecondary
            )

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = tokens.borderWidth,
                        color = colors.border,
                        shape = RoundedCornerShape(tokens.cornerRadius)
                    )
                    .background(
                        color = colors.surface,
                        shape = RoundedCornerShape(tokens.cornerRadius)
                    )
                    .padding(vertical = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.onboarding_preview_time),
                    style = typography.timerDisplay,
                    color = colors.textPrimary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            ThemeSelectorList(
                selectedTheme = selectedTheme,
                onSelectTheme = onSelectTheme
            )
        }

        PacerPrimaryButton(
            text = stringResource(R.string.onboarding_start),
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun MainShell(
    preferences: UserPreferences,
    timerState: PomodoroTimerState,
    tasks: List<TaskEntity>,
    todaySummary: DailyActivitySummary,
    activityRange: List<DailyActivitySummary>,
    recentSessions: List<PomodoroSessionEntity>,
    onSelectTheme: (AppTheme) -> Unit,
    onStartOrResumeTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSwitchPhase: (TimerPhase) -> Unit,
    onSelectPreset: (focusMinutes: Int, breakMinutes: Int) -> Unit,
    onAddTask: (title: String, dueDateEpochDay: Long?) -> Unit,
    onToggleTask: (taskId: Long, completed: Boolean) -> Unit,
    onDeleteTask: (taskId: Long) -> Unit,
    onSetAutoStartNextPhase: (Boolean) -> Unit,
    onSetQuoteAuthorFilter: (QuoteAuthorFilter) -> Unit,
    onSetCompletionSoundMode: (CompletionSoundMode) -> Unit,
    onSetVibrationEnabled: (Boolean) -> Unit,
    onTestFeedback: () -> Unit,
    onStopFeedback: () -> Unit,
    onCustomTheme: (CustomThemeConfig) -> Unit = {},
    onImportCalendar: () -> Unit = {},
    installedVersionName: String = "0.1.0",
    availableUpdate: AppUpdateInfo? = null,
    onDownloadUpdate: (String) -> Unit = {},
    onDismissUpdate: () -> Unit = {},
    availablePhonkClips: Int = 0
) {
    val colors = PacerTheme.colors
    var currentTab by rememberSaveable { mutableStateOf(PacerTab.TIMER) }
    var isFullScreenTimer by rememberSaveable { mutableStateOf(false) }
    val showFullScreenTimer = currentTab == PacerTab.TIMER && isFullScreenTimer

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            if (!showFullScreenTimer) {
                Column(
                    modifier = Modifier
                        .background(colors.background)
                        .navigationBarsPadding()
                ) {
                    HorizontalDivider(
                        thickness = PacerTheme.tokens.borderWidth,
                        color = colors.border
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PacerTab.entries.forEach { tab ->
                            val isSelected = tab == currentTab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(PacerTheme.tokens.cornerRadius))
                                    .clickable { currentTab = tab }
                                    .padding(horizontal = 4.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(tab.labelRes),
                                    style = PacerTheme.typography.caption,
                                    color = if (isSelected) colors.accent else colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (showFullScreenTimer) {
            TimerScreen(
                timerState = timerState,
                todaySummary = todaySummary,
                onStartOrResume = onStartOrResumeTimer,
                onPause = onPauseTimer,
                onReset = onResetTimer,
                onSwitchPhase = onSwitchPhase,
                onSelectPreset = onSelectPreset,
                quoteAuthorFilter = preferences.quoteAuthorFilter,
                isFullScreen = true,
                onEnterFullScreen = { isFullScreenTimer = true },
                onExitFullScreen = { isFullScreenTimer = false }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                if (availableUpdate != null) {
                    UpdateAvailableBanner(
                        update = availableUpdate,
                        onDownload = { onDownloadUpdate(availableUpdate.apkUrl) },
                        onDismiss = onDismissUpdate
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        PacerTab.TIMER -> TimerScreen(
                            timerState = timerState,
                            todaySummary = todaySummary,
                            onStartOrResume = onStartOrResumeTimer,
                            onPause = onPauseTimer,
                            onReset = onResetTimer,
                            onSwitchPhase = onSwitchPhase,
                            onSelectPreset = onSelectPreset,
                            quoteAuthorFilter = preferences.quoteAuthorFilter,
                            isFullScreen = false,
                            onEnterFullScreen = { isFullScreenTimer = true },
                            onExitFullScreen = { isFullScreenTimer = false }
                        )

                        PacerTab.TASKS -> TasksScreen(
                            onImportCalendar = onImportCalendar,
                            tasks = tasks,
                            onAddTask = onAddTask,
                            onToggleTask = onToggleTask,
                            onDeleteTask = onDeleteTask
                        )

                        PacerTab.STATS -> StatsScreen(
                            todaySummary = todaySummary,
                            activityRange = activityRange,
                            recentSessions = recentSessions
                        )

                        PacerTab.SETTINGS -> SettingsScreen(
                            onCustomTheme = onCustomTheme,
                            onImportCalendar = onImportCalendar,
                            preferences = preferences,
                            onSelectTheme = onSelectTheme,
                            onSetAutoStartNextPhase = onSetAutoStartNextPhase,
                            onSetQuoteAuthorFilter = onSetQuoteAuthorFilter,
                            onSetCompletionSoundMode = onSetCompletionSoundMode,
                            onSetVibrationEnabled = onSetVibrationEnabled,
                            onTestFeedback = onTestFeedback,
                            onStopFeedback = onStopFeedback,
                            installedVersionName = installedVersionName,
                            availableUpdate = availableUpdate,
                            onDownloadUpdate = onDownloadUpdate,
                            availablePhonkClips = availablePhonkClips
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateAvailableBanner(
    update: AppUpdateInfo,
    onDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = PacerTheme.colors
    val tokens = PacerTheme.tokens
    val dismissCd = stringResource(R.string.update_banner_dismiss_cd)
    val shape = RoundedCornerShape(tokens.cornerRadius)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = tokens.borderWidth, color = colors.border, shape = shape)
            .background(color = colors.surface, shape = shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(R.string.update_banner_text, update.versionName),
            style = PacerTheme.typography.caption,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = stringResource(R.string.update_banner_action),
            style = PacerTheme.typography.caption,
            color = colors.accent,
            modifier = Modifier
                .clickable(onClick = onDownload)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )
        Text(
            text = "×",
            style = PacerTheme.typography.caption,
            color = colors.textSecondary,
            modifier = Modifier
                .semantics { contentDescription = dismissCd }
                .clickable(onClick = onDismiss)
                .padding(start = 4.dp, end = 2.dp, top = 2.dp, bottom = 2.dp)
        )
    }
}

@Composable
private fun OnboardingPreviewContent(theme: AppTheme) {
    PacerTheme(theme = theme) {
        OnboardingThemeScreen(
            selectedTheme = theme,
            onSelectTheme = {},
            onContinue = {}
        )
    }
}

@Preview(name = "Onboarding — Paper", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun OnboardingPaperPreview() = OnboardingPreviewContent(AppTheme.PAPER)

@Preview(name = "Onboarding — Analog", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun OnboardingAnalogPreview() = OnboardingPreviewContent(AppTheme.ANALOG)

@Preview(name = "Onboarding — Dark OLED", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun OnboardingDarkOledPreview() = OnboardingPreviewContent(AppTheme.DARK_OLED)

@Preview(name = "Main Shell — Paper", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PacerRootMainPaperPreview() {
    PacerTheme(theme = AppTheme.PAPER) {
        PacerRoot(
            preferences = UserPreferences(
                selectedTheme = AppTheme.PAPER,
                onboardingCompleted = true
            ),
            timerState = PomodoroTimerState(),
            tasks = emptyList(),
            todaySummary = DailyActivitySummary(dateEpochDay = 0L, totalMinutes = 50, sessionCount = 2),
            activityRange = emptyList(),
            recentSessions = emptyList(),
            onSelectTheme = {},
            onCompleteOnboarding = {},
            onStartOrResumeTimer = {},
            onPauseTimer = {},
            onResetTimer = {},
            onSwitchPhase = {},
            onSelectPreset = { _, _ -> },
            onAddTask = { _, _ -> },
            onToggleTask = { _, _ -> },
            onDeleteTask = {},
            onSetAutoStartNextPhase = {},
            onSetQuoteAuthorFilter = {},
            onSetCompletionSoundMode = {},
            onSetVibrationEnabled = {},
            onTestFeedback = {},
            onStopFeedback = {}
        )
    }
}
