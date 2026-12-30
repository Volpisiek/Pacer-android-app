package com.pacer.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pacer.app.R
import com.pacer.app.data.model.AppTheme
import com.pacer.app.ui.theme.PacerTheme
import com.pacer.app.ui.theme.toPacerColors

@Composable
fun PacerSectionHeader(
    label: String,
    title: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = PacerTheme.typography.sectionLabel,
            color = PacerTheme.colors.accent
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            style = PacerTheme.typography.screenTitle,
            color = PacerTheme.colors.textPrimary
        )
    }
}

@Composable
fun PacerCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = PacerTheme.colors.surface,
    borderColor: Color = PacerTheme.colors.border,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = PacerTheme.tokens
    val shape = RoundedCornerShape(tokens.cornerRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(width = tokens.borderWidth, color = borderColor, shape = shape)
            .background(color = backgroundColor, shape = shape)
            .padding(16.dp),
        content = content
    )
}

@Composable
fun PacerPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = PacerTheme.colors
    val tokens = PacerTheme.tokens
    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        enabled = enabled,
        shape = RoundedCornerShape(tokens.cornerRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.accentFill,
            contentColor = colors.onAccent,
            disabledContainerColor = colors.surfaceSubtle,
            disabledContentColor = colors.textSecondary
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp
        )
    ) {
        Text(
            text = text,
            style = PacerTheme.typography.bodyNumeric
        )
    }
}

@Composable
fun PacerSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = PacerTheme.colors
    val tokens = PacerTheme.tokens
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        enabled = enabled,
        shape = RoundedCornerShape(tokens.cornerRadius),
        border = BorderStroke(width = tokens.borderWidth, color = colors.border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.background,
            contentColor = colors.textPrimary,
            disabledContentColor = colors.textSecondary
        )
    ) {
        Text(
            text = text,
            style = PacerTheme.typography.bodyNumeric
        )
    }
}

@Composable
fun ThemeSelectorList(
    selectedTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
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

    val titleRes = when (theme) {
        AppTheme.PAPER -> R.string.theme_paper
        AppTheme.ANALOG -> R.string.theme_analog
        AppTheme.DARK_OLED -> R.string.theme_dark_oled
    }
    val subtitleRes = when (theme) {
        AppTheme.PAPER -> R.string.theme_paper_subtitle
        AppTheme.ANALOG -> R.string.theme_analog_subtitle
        AppTheme.DARK_OLED -> R.string.theme_dark_oled_subtitle
    }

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
                    text = stringResource(titleRes),
                    style = PacerTheme.typography.bodyNumeric,
                    color = activeColors.textPrimary
                )
                Text(
                    text = stringResource(subtitleRes),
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
    color: Color,
    borderColor: Color
) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .background(color = color, shape = RoundedCornerShape(3.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(3.dp))
    )
}

@Composable
fun PacerCheckboxBox(
    checked: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = PacerTheme.colors
    val shape = RoundedCornerShape(4.dp)

    Box(
        modifier = modifier
            .size(22.dp)
            .background(
                color = if (checked) colors.accentFill else colors.background,
                shape = shape
            )
            .border(
                width = 1.25.dp,
                color = if (checked) colors.accent else colors.border,
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Canvas(modifier = Modifier.size(12.dp)) {
                val stroke = 2.dp.toPx()
                drawLine(
                    color = colors.onAccent,
                    start = Offset(size.width * 0.12f, size.height * 0.55f),
                    end = Offset(size.width * 0.40f, size.height * 0.85f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = colors.onAccent,
                    start = Offset(size.width * 0.40f, size.height * 0.85f),
                    end = Offset(size.width * 0.90f, size.height * 0.20f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
