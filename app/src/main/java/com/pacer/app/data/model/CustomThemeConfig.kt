package com.pacer.app.data.model

enum class ClockFont { SANS, MONOSPACE, SERIF }
enum class ClockWeight { NORMAL, MEDIUM, BOLD }
enum class Corners(val radius: Int) { SHARP(2), MODERATE(10), ROUND(20) }

// Null overrides follow the preset, including its original radius and typeface.
data class CustomThemeConfig(
    val base: AppTheme = AppTheme.PAPER,
    val accentHex: String? = null,
    val font: ClockFont? = null,
    val weight: ClockWeight = ClockWeight.MEDIUM,
    val corners: Corners? = null,
    val widgetBase: AppTheme? = null
) {
    val clockFont: ClockFont
        get() = font ?: if (base == AppTheme.ANALOG) ClockFont.MONOSPACE else ClockFont.SANS

    companion object {
        val hexPattern = Regex("#[0-9a-fA-F]{6}")
        val accents = listOf("#C05621", "#B45143", "#D97706", "#70866D", "#334D70", "#454749")
    }
}
