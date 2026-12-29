package com.pacer.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.pacer.app.data.model.AppTheme

@Immutable
data class PacerColors(
    val background: Color,
    val surface: Color,
    val surfaceSubtle: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSubtle: Color,
    val isDark: Boolean
)

val PaperColors = PacerColors(
    background = Color(0xFFF7F5F0),
    surface = Color(0xFFEFECE4),
    surfaceSubtle = Color(0xFFE7E3D9),
    border = Color(0xFFD8D3C7),
    textPrimary = Color(0xFF1F1F1F),
    textSecondary = Color(0xFF66635B),
    accent = Color(0xFFC05621),
    onAccent = Color(0xFFFFFFFF),
    accentSubtle = Color(0xFFF2E2D8),
    isDark = false
)

val AnalogColors = PacerColors(
    background = Color(0xFF1C1B1A),
    surface = Color(0xFF262422),
    surfaceSubtle = Color(0xFF302E2B),
    border = Color(0xFF45423E),
    textPrimary = Color(0xFFEAE6DF),
    textSecondary = Color(0xFFA6A199),
    accent = Color(0xFFD94848),
    onAccent = Color(0xFFFFFFFF),
    accentSubtle = Color(0xFF3B2222),
    isDark = true
)

val DarkOledColors = PacerColors(
    background = Color(0xFF000000),
    surface = Color(0xFF0A0A0A),
    surfaceSubtle = Color(0xFF141414),
    border = Color(0xFF262626),
    textPrimary = Color(0xFFE5E5E5),
    textSecondary = Color(0xFF8C8C8C),
    accent = Color(0xFFD97706),
    onAccent = Color(0xFF000000),
    accentSubtle = Color(0xFF241705),
    isDark = true
)

fun AppTheme.toPacerColors(): PacerColors = when (this) {
    AppTheme.PAPER -> PaperColors
    AppTheme.ANALOG -> AnalogColors
    AppTheme.DARK_OLED -> DarkOledColors
}

fun PacerColors.toMaterialColorScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentSubtle,
        onPrimaryContainer = textPrimary,
        secondary = textSecondary,
        onSecondary = background,
        background = background,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = surfaceSubtle,
        onSurfaceVariant = textSecondary,
        outline = border,
        outlineVariant = border,
        surfaceTint = Color.Transparent
    )
} else {
    lightColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentSubtle,
        onPrimaryContainer = textPrimary,
        secondary = textSecondary,
        onSecondary = background,
        background = background,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = surfaceSubtle,
        onSurfaceVariant = textSecondary,
        outline = border,
        outlineVariant = border,
        surfaceTint = Color.Transparent
    )
}
