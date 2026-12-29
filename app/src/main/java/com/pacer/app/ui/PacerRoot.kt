package com.pacer.app.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.pacer.app.data.model.AppTheme
import com.pacer.app.data.preferences.UserPreferences
import com.pacer.app.ui.theme.PacerTheme
import com.pacer.app.ui.theme.toPacerColors

enum class PacerTab(val label: String) {
    TIMER("Timer"),
    TASKS("Zadania"),
    STATS("Statystyki"),
    SETTINGS("Ustawienia")
}

@Composable
fun PacerRoot(
    preferences: UserPreferences,
    onSelectTheme: (AppTheme) -> Unit,
    onCompleteOnboarding: () -> Unit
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
            onSelectTheme = onSelectTheme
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
            Text(
                text = "PACER",
                style = typography.sectionLabel,
                color = colors.accent
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Wybierz motyw",
                style = typography.screenTitle,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Możesz go później zmienić w ustawieniach.",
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
                    text = "25:00",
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

        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(tokens.cornerRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.accent,
                contentColor = colors.onAccent
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp
            )
        ) {
            Text(
                text = "Zacznij",
                style = typography.bodyNumeric
            )
        }
    }
}

@Composable
private fun MainShell(
    preferences: UserPreferences,
    onSelectTheme: (AppTheme) -> Unit
) {
    val colors = PacerTheme.colors
    var currentTab by rememberSaveable { mutableStateOf(PacerTab.TIMER) }

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            Column(modifier = Modifier.background(colors.background)) {
                HorizontalDivider(
                    thickness = PacerTheme.tokens.borderWidth,
                    color = colors.border
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    PacerTab.entries.forEach { tab ->
                        val isSelected = tab == currentTab
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(PacerTheme.tokens.cornerRadius))
                                .clickable { currentTab = tab }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                style = PacerTheme.typography.caption,
                                color = if (isSelected) colors.accent else colors.textSecondary
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            when (currentTab) {
                PacerTab.TIMER -> PlaceholderSection(
                    label = "TIMER",
                    title = "${preferences.focusMinutes.toString().padStart(2, '0')}:00",
                    description = "Preset ${preferences.activePreset.label} — ekran licznika i usługa w tle powstaną w Krokach B–C.",
                    isNumericTitle = true
                )

                PacerTab.TASKS -> PlaceholderSection(
                    label = "ZADANIA",
                    title = "Lista zadań",
                    description = "Szybkie dodawanie z terminem i odhaczaniem jednym kliknięciem pojawi się w Kroku C."
                )

                PacerTab.STATS -> PlaceholderSection(
                    label = "STATYSTYKI",
                    title = "Dziś: 0 min",
                    description = "Podsumowanie sesji i siatka dni aktywności pojawią się w Kroku C."
                )

                PacerTab.SETTINGS -> SettingsThemeScreen(
                    selectedTheme = preferences.selectedTheme,
                    onSelectTheme = onSelectTheme
                )
            }
        }
    }
}

@Composable
private fun SettingsThemeScreen(
    selectedTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "USTAWIENIA",
            style = PacerTheme.typography.sectionLabel,
            color = PacerTheme.colors.accent
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Motyw aplikacji",
            style = PacerTheme.typography.screenTitle,
            color = PacerTheme.colors.textPrimary
        )
        Spacer(modifier = Modifier.height(20.dp))
        ThemeSelectorList(
            selectedTheme = selectedTheme,
            onSelectTheme = onSelectTheme
        )
    }
}

@Composable
private fun ThemeSelectorList(
    selectedTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AppTheme.entries.forEach { theme ->
            ThemeOptionRow(
                theme = theme,
                selected = theme == selectedTheme,
                onClick = { onSelectTheme(theme) }
            )
        }
    }
}

@Composable
private fun ThemeOptionRow(
    theme: AppTheme,
    selected: Boolean,
    onClick: () -> Unit
) {
    val activeColors = PacerTheme.colors
    val tokens = PacerTheme.tokens
    val previewColors = theme.toPacerColors()
    val shape = RoundedCornerShape(tokens.cornerRadius)

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = if (selected) activeColors.accentSubtle else activeColors.surface,
        border = BorderStroke(
            width = tokens.borderWidth,
            color = if (selected) activeColors.accent else activeColors.border
        ),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = theme.displayName(),
                    style = PacerTheme.typography.bodyNumeric,
                    color = activeColors.textPrimary
                )
                Text(
                    text = theme.subtitle(),
                    style = PacerTheme.typography.caption,
                    color = activeColors.textSecondary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ColorSwatch(color = previewColors.background, borderColor = activeColors.border)
                ColorSwatch(color = previewColors.textPrimary, borderColor = activeColors.border)
                ColorSwatch(color = previewColors.accent, borderColor = activeColors.border)
            }
        }
    }
}

@Composable
private fun ColorSwatch(
    color: androidx.compose.ui.graphics.Color,
    borderColor: androidx.compose.ui.graphics.Color
) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .background(color = color, shape = RoundedCornerShape(3.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(3.dp))
    )
}

@Composable
private fun PlaceholderSection(
    label: String,
    title: String,
    description: String,
    isNumericTitle: Boolean = false
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = PacerTheme.typography.sectionLabel,
            color = PacerTheme.colors.accent
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = if (isNumericTitle) {
                PacerTheme.typography.timerDisplay
            } else {
                PacerTheme.typography.screenTitle
            },
            color = PacerTheme.colors.textPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = PacerTheme.typography.body,
            color = PacerTheme.colors.textSecondary
        )
    }
}

private fun AppTheme.displayName(): String = when (this) {
    AppTheme.PAPER -> "Paper"
    AppTheme.ANALOG -> "Analog"
    AppTheme.DARK_OLED -> "Dark OLED"
}

private fun AppTheme.subtitle(): String = when (this) {
    AppTheme.PAPER -> "Jasny papier i terakota"
    AppTheme.ANALOG -> "Grafit, krem i retro-minutnik"
    AppTheme.DARK_OLED -> "Czysta czerń i bursztyn"
}
