package com.pacer.app.ui.timer

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.pacer.app.R
import com.pacer.app.data.local.model.DailyActivitySummary
import com.pacer.app.data.model.AppTheme
import com.pacer.app.data.model.PacerQuotes
import com.pacer.app.data.model.PomodoroPresets
import com.pacer.app.data.model.Quote
import com.pacer.app.data.model.QuoteAuthorFilter
import com.pacer.app.service.PomodoroTimerState
import com.pacer.app.service.TimerPhase
import com.pacer.app.service.TimerStatus
import com.pacer.app.ui.components.PacerPrimaryButton
import com.pacer.app.ui.components.PacerSecondaryButton
import com.pacer.app.ui.theme.PacerTheme

@Composable
fun TimerScreen(
    timerState: PomodoroTimerState,
    todaySummary: DailyActivitySummary,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onSwitchPhase: (TimerPhase) -> Unit,
    onSelectPreset: (focusMinutes: Int, breakMinutes: Int) -> Unit,
    modifier: Modifier = Modifier,
    quoteAuthorFilter: QuoteAuthorFilter = QuoteAuthorFilter.ALL,
    isFullScreen: Boolean = false,
    onEnterFullScreen: () -> Unit = {},
    onExitFullScreen: () -> Unit = {}
) {
    val context = LocalContext.current
    val isInspectionMode = LocalInspectionMode.current
    val colors = PacerTheme.colors
    val typography = PacerTheme.typography
    val tokens = PacerTheme.tokens

    var showCustomDialog by remember { mutableStateOf(false) }
    var activeQuote by remember(quoteAuthorFilter) { mutableStateOf(PacerQuotes.forFilter(quoteAuthorFilter).first()) }

    val elapsedMinute = (timerState.totalMillis - timerState.remainingMillis) / 60_000L
    LaunchedEffect(timerState.sessionNonce, quoteAuthorFilter, elapsedMinute) {
        if (!isInspectionMode && timerState.status == TimerStatus.RUNNING) {
            activeQuote = PacerQuotes.pickRandom(quoteAuthorFilter, exclude = activeQuote)
        } else if (isInspectionMode) {
            activeQuote = PacerQuotes.forFilter(quoteAuthorFilter).first()
        }
    }

    val startAndEnterFullScreen: () -> Unit = {
        val wasIdle = timerState.status == TimerStatus.IDLE
        onStartOrResume()
        if (wasIdle && !isFullScreen) {
            onEnterFullScreen()
        }
    }

    val handleStartTap: () -> Unit = if (isInspectionMode) {
        startAndEnterFullScreen
    } else {
        rememberNotificationStartHandler(
            context = context,
            isIdle = timerState.status == TimerStatus.IDLE,
            onStartOrResume = startAndEnterFullScreen
        )
    }

    if (isFullScreen) {
        FullScreenTimerContent(
            timerState = timerState,
            activeQuote = activeQuote,
            onPrimaryAction = {
                if (timerState.status == TimerStatus.RUNNING) {
                    onPause()
                } else {
                    handleStartTap()
                }
            },
            onFinish = {
                if (timerState.isActive) {
                    onReset()
                }
                onExitFullScreen()
            },
            onExit = onExitFullScreen,
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PhaseTabButton(
                text = stringResource(R.string.timer_phase_focus),
                selected = timerState.phase == TimerPhase.FOCUS,
                onClick = { onSwitchPhase(TimerPhase.FOCUS) },
                modifier = Modifier.weight(1f)
            )
            PhaseTabButton(
                text = stringResource(R.string.timer_phase_break),
                selected = timerState.phase == TimerPhase.BREAK,
                onClick = { onSwitchPhase(TimerPhase.BREAK) },
                modifier = Modifier.weight(1f)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (timerState.phase == TimerPhase.FOCUS) {
                    stringResource(R.string.timer_cycle_session, timerState.completedFocusInCycle + 1)
                } else {
                    stringResource(R.string.timer_phase_break).uppercase()
                },
                style = typography.sectionLabel,
                color = colors.accent
            )

            Spacer(modifier = Modifier.height(14.dp))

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
                    .padding(horizontal = 24.dp, vertical = 42.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = timerState.formattedRemaining,
                        style = typography.timerDisplay,
                        color = colors.textPrimary
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(color = colors.surfaceSubtle)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(timerState.progress)
                                .background(color = colors.accent)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = when {
                            timerState.status == TimerStatus.PAUSED ->
                                stringResource(R.string.timer_status_paused)
                            timerState.status == TimerStatus.RUNNING && timerState.phase == TimerPhase.FOCUS ->
                                stringResource(R.string.timer_phase_focus)
                            timerState.status == TimerStatus.RUNNING ->
                                stringResource(R.string.timer_phase_break)
                            timerState.phase == TimerPhase.FOCUS ->
                                stringResource(R.string.timer_ready_hint)
                            else ->
                                stringResource(R.string.timer_break_ready_hint)
                        },
                        style = typography.caption,
                        color = colors.textSecondary
                    )

                    if (timerState.status == TimerStatus.RUNNING) {
                        Spacer(modifier = Modifier.height(18.dp))
                        ActiveSessionQuote(quote = activeQuote)
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val primaryLabel = when (timerState.status) {
                    TimerStatus.IDLE -> stringResource(R.string.timer_action_start)
                    TimerStatus.RUNNING -> stringResource(R.string.timer_action_pause)
                    TimerStatus.PAUSED -> stringResource(R.string.timer_action_resume)
                }
                PacerPrimaryButton(
                    text = primaryLabel,
                    onClick = {
                        if (timerState.status == TimerStatus.RUNNING) {
                            onPause()
                        } else {
                            handleStartTap()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                if (timerState.isActive) {
                    PacerSecondaryButton(
                        text = stringResource(R.string.timer_action_reset),
                        onClick = onReset,
                        modifier = Modifier.weight(0.55f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            TextButton(onClick = onEnterFullScreen) {
                Text(
                    text = stringResource(R.string.timer_action_fullscreen),
                    style = typography.caption,
                    color = colors.textSecondary
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PomodoroPresets.defaults.forEach { preset ->
                    val isSelected = timerState.preset == preset
                    PresetChip(
                        label = "${preset.focusMinutes}/${preset.breakMinutes}",
                        selected = isSelected,
                        enabled = timerState.status == TimerStatus.IDLE,
                        onClick = { onSelectPreset(preset.focusMinutes, preset.breakMinutes) },
                        modifier = Modifier.weight(1f)
                    )
                }

                val isCustomActive = PomodoroPresets.defaults.none { it == timerState.preset }
                PresetChip(
                    label = if (isCustomActive) {
                        "${timerState.preset.focusMinutes}/${timerState.preset.breakMinutes}"
                    } else {
                        stringResource(R.string.timer_preset_custom)
                    },
                    selected = isCustomActive,
                    enabled = timerState.status == TimerStatus.IDLE,
                    onClick = { showCustomDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(
                        R.string.timer_today_summary,
                        todaySummary.totalMinutes,
                        todaySummary.sessionCount
                    ),
                    style = typography.bodyNumeric,
                    color = colors.textSecondary
                )
            }
        }
    }

    if (showCustomDialog) {
        CustomPresetDialog(
            initialFocus = timerState.preset.focusMinutes,
            initialBreak = timerState.preset.breakMinutes,
            onDismiss = { showCustomDialog = false },
            onSave = { focus, rest ->
                onSelectPreset(focus, rest)
                showCustomDialog = false
            }
        )
    }
}

@Composable
private fun PhaseTabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PacerTheme.colors
    val tokens = PacerTheme.tokens
    Surface(
        onClick = onClick,
        modifier = modifier.height(42.dp),
        shape = RoundedCornerShape(tokens.cornerRadius),
        color = if (selected) colors.surface else colors.background,
        border = BorderStroke(
            width = tokens.borderWidth,
            color = if (selected) colors.accent else colors.border
        ),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = PacerTheme.typography.bodyNumeric,
                color = if (selected) colors.accent else colors.textSecondary
            )
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PacerTheme.colors
    val tokens = PacerTheme.tokens
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(tokens.cornerRadius),
        color = if (selected) colors.accentSubtle else colors.surface,
        border = BorderStroke(
            width = tokens.borderWidth,
            color = if (selected) colors.accent else colors.border
        ),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = PacerTheme.typography.caption,
                color = when {
                    !enabled -> colors.textSecondary.copy(alpha = 0.55f)
                    selected -> colors.accent
                    else -> colors.textPrimary
                }
            )
        }
    }
}

@Composable
private fun CustomPresetDialog(
    initialFocus: Int,
    initialBreak: Int,
    onDismiss: () -> Unit,
    onSave: (focusMinutes: Int, breakMinutes: Int) -> Unit
) {
    val colors = PacerTheme.colors
    var focusText by remember { mutableStateOf(initialFocus.toString()) }
    var breakText by remember { mutableStateOf(initialBreak.toString()) }

    val parsedFocus = focusText.toIntOrNull()
    val parsedBreak = breakText.toIntOrNull()
    val isValid = parsedFocus != null &&
        parsedBreak != null &&
        parsedFocus in PomodoroPresets.MIN_FOCUS_MINUTES..PomodoroPresets.MAX_FOCUS_MINUTES &&
        parsedBreak in PomodoroPresets.MIN_BREAK_MINUTES..PomodoroPresets.MAX_BREAK_MINUTES

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.background,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(PacerTheme.tokens.cornerRadius),
        title = {
            Text(
                text = stringResource(R.string.timer_custom_dialog_title),
                style = PacerTheme.typography.screenTitle,
                color = colors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = focusText,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() } && value.length <= 3) {
                            focusText = value
                        }
                    },
                    label = { Text(stringResource(R.string.timer_custom_focus_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.border,
                        focusedLabelColor = colors.accent,
                        unfocusedLabelColor = colors.textSecondary,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        cursorColor = colors.accent
                    )
                )
                OutlinedTextField(
                    value = breakText,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() } && value.length <= 2) {
                            breakText = value
                        }
                    },
                    label = { Text(stringResource(R.string.timer_custom_break_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.border,
                        focusedLabelColor = colors.accent,
                        unfocusedLabelColor = colors.textSecondary,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        cursorColor = colors.accent
                    )
                )
                Text(
                    text = stringResource(R.string.timer_custom_validation_hint),
                    style = PacerTheme.typography.caption,
                    color = colors.textSecondary
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (isValid && parsedFocus != null && parsedBreak != null) {
                        onSave(parsedFocus, parsedBreak)
                    }
                },
                enabled = isValid
            ) {
                Text(
                    text = stringResource(R.string.timer_custom_save),
                    style = PacerTheme.typography.bodyNumeric,
                    color = if (isValid) colors.accent else colors.textSecondary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.timer_custom_cancel),
                    style = PacerTheme.typography.bodyNumeric,
                    color = colors.textSecondary
                )
            }
        }
    )
}

@Composable
private fun rememberNotificationStartHandler(
    context: android.content.Context,
    isIdle: Boolean,
    onStartOrResume: () -> Unit
): () -> Unit {
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onStartOrResume()
    }

    return {
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED

        if (needsPermission && isIdle) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onStartOrResume()
        }
    }
}

@Composable
private fun TimerPreviewContent(
    theme: AppTheme,
    state: PomodoroTimerState
) {
    PacerTheme(theme = theme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PacerTheme.colors.background)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            TimerScreen(
                timerState = state,
                todaySummary = DailyActivitySummary(dateEpochDay = 0L, totalMinutes = 50, sessionCount = 2),
                onStartOrResume = {},
                onPause = {},
                onReset = {},
                onSwitchPhase = {},
                onSelectPreset = { _, _ -> }
            )
        }
    }
}

@Preview(name = "Timer — Paper", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun TimerScreenPaperPreview() {
    TimerPreviewContent(
        theme = AppTheme.PAPER,
        state = PomodoroTimerState(
            phase = TimerPhase.FOCUS,
            status = TimerStatus.PAUSED,
            preset = PomodoroPresets.CLASSIC,
            totalMillis = 25 * 60_000L,
            remainingMillis = 12 * 60_000L + 45_000L,
            completedFocusInCycle = 2
        )
    )
}

@Preview(name = "Timer — Analog", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun TimerScreenAnalogPreview() {
    TimerPreviewContent(
        theme = AppTheme.ANALOG,
        state = PomodoroTimerState(
            phase = TimerPhase.FOCUS,
            status = TimerStatus.IDLE,
            preset = PomodoroPresets.CLASSIC,
            totalMillis = 25 * 60_000L,
            remainingMillis = 25 * 60_000L,
            completedFocusInCycle = 0
        )
    )
}

@Composable
private fun ActiveSessionQuote(
    quote: Quote,
    modifier: Modifier = Modifier
) {
    Crossfade(quote, modifier, animationSpec = tween(350), label = "quote") {
        QuoteBody(it)
    }
}

@Composable
private fun QuoteBody(quote: Quote) {
    val colors = PacerTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "“${quote.text}”",
            style = PacerTheme.typography.caption.copy(
                fontSize = 13.sp,
                lineHeight = 19.sp,
                fontStyle = FontStyle.Italic
            ),
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "— ${quote.author}",
            style = PacerTheme.typography.caption.copy(fontSize = 11.sp),
            color = colors.textSecondary.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FullScreenTimerContent(
    timerState: PomodoroTimerState,
    activeQuote: Quote,
    onPrimaryAction: () -> Unit,
    onFinish: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PacerTheme.colors
    val typography = PacerTheme.typography

    val phaseText = if (timerState.phase == TimerPhase.FOCUS) {
        stringResource(R.string.timer_phase_focus)
    } else {
        stringResource(R.string.timer_phase_break)
    }
    val statusHint = when {
        timerState.status == TimerStatus.PAUSED ->
            stringResource(R.string.timer_status_paused)
        timerState.status == TimerStatus.RUNNING && timerState.phase == TimerPhase.FOCUS ->
            stringResource(R.string.timer_phase_focus)
        timerState.status == TimerStatus.RUNNING ->
            stringResource(R.string.timer_phase_break)
        timerState.phase == TimerPhase.FOCUS ->
            stringResource(R.string.timer_ready_hint)
        else ->
            stringResource(R.string.timer_break_ready_hint)
    }
    val primaryLabel = when (timerState.status) {
        TimerStatus.IDLE -> stringResource(R.string.timer_action_start)
        TimerStatus.RUNNING -> stringResource(R.string.timer_action_pause)
        TimerStatus.PAUSED -> stringResource(R.string.timer_action_resume)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .safeDrawingPadding()
            .padding(horizontal = 28.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (timerState.phase == TimerPhase.FOCUS) {
                    "$phaseText • ${stringResource(R.string.timer_cycle_session, timerState.completedFocusInCycle + 1)}"
                } else {
                    phaseText.uppercase()
                },
                style = typography.sectionLabel,
                color = colors.accent
            )

            Text(
                text = stringResource(R.string.timer_action_exit_fullscreen),
                style = typography.bodyNumeric,
                color = colors.textSecondary,
                modifier = Modifier
                    .clickable(onClick = onExit)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = timerState.formattedRemaining,
                style = typography.timerDisplay.copy(
                    fontSize = 84.sp,
                    lineHeight = 92.sp
                ),
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(color = colors.surfaceSubtle)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(timerState.progress)
                        .background(color = colors.accent)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = statusHint,
                style = typography.caption,
                color = colors.textSecondary
            )

            if (timerState.status == TimerStatus.RUNNING) {
                Spacer(modifier = Modifier.height(28.dp))
                ActiveSessionQuote(quote = activeQuote)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PacerPrimaryButton(
                text = primaryLabel,
                onClick = onPrimaryAction,
                modifier = Modifier.weight(1f)
            )
            PacerSecondaryButton(
                text = if (timerState.isActive) {
                    stringResource(R.string.timer_action_finish)
                } else {
                    stringResource(R.string.timer_action_exit_fullscreen)
                },
                onClick = onFinish,
                modifier = Modifier.weight(0.6f)
            )
        }
    }
}

@Preview(name = "Timer — Dark OLED", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun TimerScreenDarkOledPreview() {
    TimerPreviewContent(
        theme = AppTheme.DARK_OLED,
        state = PomodoroTimerState(
            phase = TimerPhase.FOCUS,
            status = TimerStatus.RUNNING,
            preset = PomodoroPresets.CLASSIC,
            totalMillis = 25 * 60_000L,
            remainingMillis = 18 * 60_000L + 20_000L,
            completedFocusInCycle = 1
        )
    )
}

@Preview(name = "Timer Full Screen — Dark OLED", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun TimerFullScreenDarkOledPreview() {
    PacerTheme(theme = AppTheme.DARK_OLED) {
        TimerScreen(
            timerState = PomodoroTimerState(
                phase = TimerPhase.FOCUS,
                status = TimerStatus.RUNNING,
                preset = PomodoroPresets.CLASSIC,
                totalMillis = 25 * 60_000L,
                remainingMillis = 18 * 60_000L + 20_000L,
                completedFocusInCycle = 1
            ),
            todaySummary = DailyActivitySummary(dateEpochDay = 0L, totalMinutes = 50, sessionCount = 2),
            onStartOrResume = {},
            onPause = {},
            onReset = {},
            onSwitchPhase = {},
            onSelectPreset = { _, _ -> },
            isFullScreen = true
        )
    }
}

