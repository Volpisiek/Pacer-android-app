package com.pacer.app.ui.settings

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
import com.pacer.app.data.preferences.UserPreferences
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
    onSetSoundEnabled: (Boolean) -> Unit,
    onSetVibrationEnabled: (Boolean) -> Unit,
    onTestFeedback: () -> Unit,
    modifier: Modifier = Modifier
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
                text = stringResource(R.string.settings_feedback_title),
                style = typography.bodyNumeric,
                color = colors.textPrimary
            )

            PacerCard {
                ToggleSettingRow(
                    title = stringResource(R.string.settings_sound_title),
                    subtitle = stringResource(R.string.settings_sound_subtitle),
                    checked = preferences.soundEnabled,
                    onCheckedChange = onSetSoundEnabled
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(thickness = 1.dp, color = colors.border)
                Spacer(modifier = Modifier.height(12.dp))

                ToggleSettingRow(
                    title = stringResource(R.string.settings_vibration_title),
                    subtitle = stringResource(R.string.settings_vibration_subtitle),
                    checked = preferences.vibrationEnabled,
                    onCheckedChange = onSetVibrationEnabled
                )

                Spacer(modifier = Modifier.height(14.dp))

                PacerSecondaryButton(
                    text = stringResource(R.string.settings_test_feedback),
                    onClick = onTestFeedback,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Text(
            text = stringResource(R.string.settings_offline_footer),
            style = typography.caption,
            color = colors.textSecondary
        )
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = PacerTheme.colors
    val typography = PacerTheme.typography

    Row(
        modifier = Modifier.fillMaxWidth(),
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
                checkedTrackColor = colors.accent,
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
                    soundEnabled = true,
                    vibrationEnabled = true
                ),
                onSelectTheme = {},
                onSetAutoStartNextPhase = {},
                onSetSoundEnabled = {},
                onSetVibrationEnabled = {},
                onTestFeedback = {}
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
