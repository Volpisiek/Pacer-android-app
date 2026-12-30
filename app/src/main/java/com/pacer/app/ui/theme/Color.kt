package com.pacer.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.pacer.app.data.model.AppTheme
import com.pacer.app.data.model.CustomThemeConfig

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
    val isDark: Boolean,
    val accentFill: Color = accent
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

fun CustomThemeConfig.toPacerColors(widget: Boolean = false): PacerColors {
    val palette = (if (widget) widgetBase ?: base else base).toPacerColors()
    val fill = accentHex?.let { Color(0xFF000000L or it.drop(1).toLong(16)) } ?: palette.accent
    val subtle = if (accentHex == null) palette.accentSubtle else lerp(palette.background, fill, 0.13f)
    // Keep the exact chosen fill. Adjust small labels independently on low-contrast surfaces.
    val ink = if (accentHex == null) fill else (0..10).asSequence()
        .map { lerp(fill, palette.textPrimary, it / 10f) }
        .firstOrNull { candidate ->
            listOf(palette.background, palette.surface, subtle).all { surface ->
                val a = candidate.luminance() + 0.05f
                val b = surface.luminance() + 0.05f
                maxOf(a, b) / minOf(a, b) >= 4.5f
            }
        } ?: palette.textPrimary
    return palette.copy(
        accent = ink,
        accentFill = fill,
        onAccent = if (fill.luminance() > 0.17913f) Color.Black else Color.White,
        accentSubtle = subtle
    )
}

fun PacerColors.toMaterialColorScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = accentFill,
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
        primary = accentFill,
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
