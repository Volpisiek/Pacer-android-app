package com.pacer.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.pacer.app.data.model.AppTheme

@Immutable
data class PacerTypography(
    val timerDisplay: TextStyle,
    val statValue: TextStyle,
    val screenTitle: TextStyle,
    val sectionLabel: TextStyle,
    val body: TextStyle,
    val bodyNumeric: TextStyle,
    val caption: TextStyle
)

fun AppTheme.toPacerTypography(): PacerTypography {
    val numericFamily = if (this == AppTheme.ANALOG) {
        FontFamily.Monospace
    } else {
        FontFamily.SansSerif
    }

    return PacerTypography(
        timerDisplay = TextStyle(
            fontFamily = numericFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 68.sp,
            lineHeight = 76.sp,
            letterSpacing = (-1).sp,
            fontFeatureSettings = "tnum"
        ),
        statValue = TextStyle(
            fontFamily = numericFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontFeatureSettings = "tnum"
        ),
        screenTitle = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            letterSpacing = (-0.2).sp
        ),
        sectionLabel = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.8.sp
        ),
        body = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        bodyNumeric = TextStyle(
            fontFamily = numericFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            fontFeatureSettings = "tnum"
        ),
        caption = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontFeatureSettings = "tnum"
        )
    )
}

fun PacerTypography.toMaterialTypography(): Typography = Typography(
    displayLarge = timerDisplay,
    headlineMedium = statValue,
    titleLarge = screenTitle,
    bodyLarge = body,
    bodyMedium = bodyNumeric,
    labelMedium = sectionLabel
)
