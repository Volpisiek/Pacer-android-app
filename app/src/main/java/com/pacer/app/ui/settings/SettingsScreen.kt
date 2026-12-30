package com.pacer.app.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pacer.app.R
import com.pacer.app.data.model.AppTheme
import com.pacer.app.data.model.CustomThemeConfig
import com.pacer.app.data.model.CompletionSoundMode
import com.pacer.app.data.model.QuoteAuthorFilter
import com.pacer.app.data.preferences.UserPreferences
import com.pacer.app.data.update.AppUpdateInfo
import com.pacer.app.ui.components.PacerCard
import com.pacer.app.ui.components.PacerSecondaryButton
import com.pacer.app.ui.components.PacerSectionHeader
import com.pacer.app.ui.components.ThemeSelectorList
import com.pacer.app.ui.theme.PacerTheme

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onSelectTheme: (AppTheme) -> Unit,
    onSetAutoStartNextPhase: (Boolean) -> Unit,
    onSetQuoteAuthorFilter: (QuoteAuthorFilter) -> Unit,
    onSetCompletionSoundMode: (CompletionSoundMode) -> Unit,
    onSetVibrationEnabled: (Boolean) -> Unit,
    onTestFeedback: () -> Unit,
    onStopFeedback: () -> Unit,
    modifier: Modifier = Modifier,
    installedVersionName: String = "0.1.0",
    availableUpdate: AppUpdateInfo? = null,
    onDownloadUpdate: (String) -> Unit = {},
    onCustomTheme: (CustomThemeConfig) -> Unit = {},
    onImportCalendar: () -> Unit = {},
    availablePhonkClips: Int = 0
) {
    val colors = PacerTheme.colors
    val typography = PacerTheme.typography

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column {
            PacerSectionHeader(
                label = stringResource(R.string.settings_section_label),
                title = stringResource(R.string.settings_theme_title)
            )
            Spacer(modifier = Modifier.height(14.dp))
            ThemeSelectorList(
                selectedTheme = preferences.selectedTheme,
                onSelectTheme = onSelectTheme
            )
        }

        CustomThemeEditor(preferences.customTheme, onCustomTheme)
        PacerSecondaryButton(
            text = stringResource(R.string.calendar_import),
            onClick = onImportCalendar,
            modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.settings_cycle_title),
                style = typography.bodyNumeric,
                color = colors.textPrimary
            )

            PacerCard {
                ToggleSettingRow(
                    title = stringResource(R.string.settings_auto_start_title),
                    subtitle = stringResource(R.string.settings_auto_start_subtitle),
                    checked = preferences.autoStartNextPhase,
                    onCheckedChange = onSetAutoStartNextPhase
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.settings_quotes_title),
                style = typography.bodyNumeric,
                color = colors.textPrimary
            )

            PacerCard {
                Text(
                    text = stringResource(R.string.settings_quotes_subtitle),
                    style = typography.caption,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuoteAuthorFilter.entries.forEach { filter ->
                        val labelRes = when (filter) {
                            QuoteAuthorFilter.ALL -> R.string.quote_author_all
                            QuoteAuthorFilter.MUSIC -> R.string.quote_author_music
                            QuoteAuthorFilter.SCIENCE -> R.string.quote_author_science
                        }
                        val selected = filter == preferences.quoteAuthorFilter
                        Surface(
                            onClick = { onSetQuoteAuthorFilter(filter) },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp),
                            shape = RoundedCornerShape(PacerTheme.tokens.cornerRadius),
                            color = if (selected) colors.accentSubtle else colors.background,
                            border = BorderStroke(
                                width = PacerTheme.tokens.borderWidth,
                                color = if (selected) colors.accent else colors.border
                            ),
                            shadowElevation = 0.dp,
                            tonalElevation = 0.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(labelRes),
                                    style = typography.caption,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    color = if (selected) colors.accent else colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.settings_feedback_title),
                style = typography.bodyNumeric,
                color = colors.textPrimary
            )

            PacerCard {
                CompletionSoundMode.entries.forEachIndexed { index, mode ->
                    SoundModeOptionRow(
                        mode = mode,
                        selected = mode == preferences.completionSoundMode,
                        availablePhonkClips = availablePhonkClips,
                        onClick = { onSetCompletionSoundMode(mode) }
                    )
                    if (index < CompletionSoundMode.entries.lastIndex) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                if (
                    preferences.completionSoundMode == CompletionSoundMode.GONG ||
                    preferences.completionSoundMode == CompletionSoundMode.PHONK_MEME
                ) {
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(thickness = 1.dp, color = colors.border)
                    Spacer(modifier = Modifier.height(12.dp))

                    ToggleSettingRow(
                        title = stringResource(R.string.settings_vibration_title),
                        subtitle = stringResource(R.string.settings_vibration_subtitle),
                        checked = preferences.vibrationEnabled,
                        onCheckedChange = onSetVibrationEnabled
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PacerSecondaryButton(
                        text = stringResource(R.string.settings_test_feedback),
                        onClick = onTestFeedback,
                        modifier = Modifier.weight(1f)
                    )
                    PacerSecondaryButton(
                        text = stringResource(R.string.settings_stop_feedback),
                        onClick = onStopFeedback,
                        modifier = Modifier.weight(0.75f)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.settings_version_footer, installedVersionName),
                style = typography.caption,
                color = colors.textSecondary
            )
            if (availableUpdate != null) {
                Text(
                    text = stringResource(R.string.settings_update_available, availableUpdate.versionName),
                    style = typography.caption,
                    color = colors.accent,
                    modifier = Modifier
                        .clickable { onDownloadUpdate(availableUpdate.apkUrl) }
                        .padding(vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun SoundModeOptionRow(
    mode: CompletionSoundMode,
    selected: Boolean,
    availablePhonkClips: Int,
    onClick: () -> Unit
) {
    val colors = PacerTheme.colors
    val tokens = PacerTheme.tokens

    val titleRes = when (mode) {
        CompletionSoundMode.GONG -> R.string.settings_sound_mode_gong
        CompletionSoundMode.PHONK_MEME -> R.string.settings_sound_mode_phonk
        CompletionSoundMode.VIBRATION_ONLY -> R.string.settings_sound_mode_vibration
        CompletionSoundMode.SILENT -> R.string.settings_sound_mode_silent
    }
    val subtitleText = when (mode) {
        CompletionSoundMode.GONG -> stringResource(R.string.settings_sound_mode_gong_subtitle)
        CompletionSoundMode.PHONK_MEME -> stringResource(
            R.string.settings_sound_mode_phonk_status,
            availablePhonkClips,
            6
        )
        CompletionSoundMode.VIBRATION_ONLY -> stringResource(R.string.settings_sound_mode_vibration_subtitle)
        CompletionSoundMode.SILENT -> stringResource(R.string.settings_sound_mode_silent_subtitle)
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(tokens.cornerRadius),
        color = if (selected) colors.accentSubtle else colors.background,
        border = BorderStroke(
            width = tokens.borderWidth,
            color = if (selected) colors.accent else colors.border
        ),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(titleRes),
                    style = PacerTheme.typography.bodyNumeric,
                    color = if (selected) colors.accent else colors.textPrimary
                )
                Text(
                    text = subtitleText,
                    style = PacerTheme.typography.caption,
                    color = colors.textSecondary
                )
            }
            Text(
                text = if (selected) "●" else "○",
                style = PacerTheme.typography.bodyNumeric,
                color = if (selected) colors.accent else colors.textSecondary
            )
        }
    }
}

@Composable
internal fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = PacerTheme.colors
    val typography = PacerTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = typography.bodyNumeric,
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                style = typography.caption,
                color = colors.textSecondary
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onAccent,
                checkedTrackColor = colors.accentFill,
                checkedBorderColor = colors.accent,
                uncheckedThumbColor = colors.textSecondary,
                uncheckedTrackColor = colors.background,
                uncheckedBorderColor = colors.border
            )
        )
    }
}

@Composable
private fun SettingsPreviewContent(theme: AppTheme) {
    PacerTheme(theme = theme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PacerTheme.colors.background)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            SettingsScreen(
                preferences = UserPreferences(
                    selectedTheme = theme,
                    onboardingCompleted = true,
                    completionSoundMode = CompletionSoundMode.PHONK_MEME,
                    vibrationEnabled = true,
                    quoteAuthorFilter = QuoteAuthorFilter.ALL
                ),
                onSelectTheme = {},
                onSetAutoStartNextPhase = {},
                onSetQuoteAuthorFilter = {},
                onSetCompletionSoundMode = {},
                onSetVibrationEnabled = {},
                onTestFeedback = {},
                onStopFeedback = {}
            )
        }
    }
}

@Preview(name = "Settings — Paper", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SettingsScreenPaperPreview() = SettingsPreviewContent(AppTheme.PAPER)

@Preview(name = "Settings — Analog", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SettingsScreenAnalogPreview() = SettingsPreviewContent(AppTheme.ANALOG)

@Preview(name = "Settings — Dark OLED", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SettingsScreenDarkOledPreview() = SettingsPreviewContent(AppTheme.DARK_OLED)
