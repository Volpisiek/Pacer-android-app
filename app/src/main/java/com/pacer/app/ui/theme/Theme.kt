package com.pacer.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.pacer.app.data.model.AppTheme
import com.pacer.app.data.model.ClockFont
import com.pacer.app.data.model.ClockWeight
import com.pacer.app.data.model.CustomThemeConfig

@Immutable
data class PacerTokens(
    val cornerRadius: Dp,
    val borderWidth: Dp
)

fun AppTheme.toPacerTokens(): PacerTokens = when (this) {
    AppTheme.PAPER -> PacerTokens(cornerRadius = 8.dp, borderWidth = 1.dp)
    AppTheme.ANALOG -> PacerTokens(cornerRadius = 4.dp, borderWidth = 1.5.dp)
    AppTheme.DARK_OLED -> PacerTokens(cornerRadius = 6.dp, borderWidth = 1.dp)
}

val LocalPacerColors = staticCompositionLocalOf { PaperColors }
val LocalPacerTypography = staticCompositionLocalOf { AppTheme.PAPER.toPacerTypography() }
val LocalPacerTokens = staticCompositionLocalOf { AppTheme.PAPER.toPacerTokens() }

object PacerTheme {
    val colors: PacerColors
        @Composable
        @ReadOnlyComposable
        get() = LocalPacerColors.current

    val typography: PacerTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalPacerTypography.current

    val tokens: PacerTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalPacerTokens.current
}

@Composable
fun PacerTheme(
    theme: AppTheme = AppTheme.PAPER,
    config: CustomThemeConfig = CustomThemeConfig(theme),
    content: @Composable () -> Unit
) {
    val colors = config.toPacerColors()
    val preset = config.base.toPacerTypography()
    val typography = preset.copy(timerDisplay = preset.timerDisplay.copy(
        fontFamily = when (config.clockFont) {
            ClockFont.SANS -> FontFamily.SansSerif
            ClockFont.MONOSPACE -> FontFamily.Monospace
            ClockFont.SERIF -> FontFamily.Serif
        },
        fontWeight = when (config.weight) {
            ClockWeight.NORMAL -> FontWeight.Normal
            ClockWeight.MEDIUM -> FontWeight.Medium
            ClockWeight.BOLD -> FontWeight.Bold
        },
        fontFeatureSettings = "tnum"
    ))
    val defaults = config.base.toPacerTokens()
    val tokens = config.corners?.let { defaults.copy(cornerRadius = it.radius.dp) } ?: defaults

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !colors.isDark
            insetsController.isAppearanceLightNavigationBars = !colors.isDark
        }
    }

    CompositionLocalProvider(
        LocalPacerColors provides colors,
        LocalPacerTypography provides typography,
        LocalPacerTokens provides tokens
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterialColorScheme(),
            typography = typography.toMaterialTypography(),
            content = content
        )
    }
}
