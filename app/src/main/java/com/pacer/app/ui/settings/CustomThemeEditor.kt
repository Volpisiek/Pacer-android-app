package com.pacer.app.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pacer.app.R
import com.pacer.app.data.model.AppTheme
import com.pacer.app.data.model.ClockFont
import com.pacer.app.data.model.ClockWeight
import com.pacer.app.data.model.Corners
import com.pacer.app.data.model.CustomThemeConfig
import com.pacer.app.ui.components.PacerCard
import com.pacer.app.ui.components.PacerSecondaryButton
import com.pacer.app.ui.theme.PacerTheme

@Composable
internal fun CustomThemeEditor(config: CustomThemeConfig, save: (CustomThemeConfig) -> Unit) {
    val colors = PacerTheme.colors
    val type = PacerTheme.typography
    val bases = listOf(R.string.base_light, R.string.base_graphite, R.string.base_oled).map { stringResource(it) }
    val current = "#%06X".format(colors.accentFill.toArgb() and 0xffffff)
    var hex by remember(current, config.base) { mutableStateOf(current) }
    val valid = CustomThemeConfig.hexPattern.matches(hex)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.custom_theme), style = type.bodyNumeric, color = colors.textPrimary)
        PacerCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Options(R.string.theme_base, bases, config.base.ordinal) {
                    save(config.copy(base = AppTheme.entries[it]))
                }
                Text(stringResource(R.string.theme_accent), style = type.caption, color = colors.textSecondary)
                Row(Modifier.fillMaxWidth()) {
                    CustomThemeConfig.accents.forEach { swatch ->
                        Box(
                            Modifier.weight(1f).height(40.dp).semantics { contentDescription = swatch }
                                .clickable { hex = swatch; save(config.copy(accentHex = swatch)) },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(Modifier.size(32.dp)
                                .border(1.dp, if (current == swatch) colors.textPrimary else colors.border, CircleShape)
                                .padding(3.dp).background(Color(android.graphics.Color.parseColor(swatch)), CircleShape))
                        }
                    }
                }
                OutlinedTextField(
                    value = hex,
                    onValueChange = { hex = it.trim().uppercase() },
                    label = { Text(stringResource(R.string.theme_hex), style = type.caption) },
                    textStyle = type.bodyNumeric,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PacerTheme.tokens.cornerRadius),
                    singleLine = true,
                    isError = !valid,
                    trailingIcon = {
                        TextButton(enabled = valid && hex != current, onClick = { save(config.copy(accentHex = hex)) }) {
                            Text(stringResource(R.string.theme_save), color = if (valid && hex != current) colors.accent else colors.textSecondary)
                        }
                    }
                )
                Text("25:00", style = type.timerDisplay.copy(fontSize = 34.sp, lineHeight = 40.sp),
                    color = colors.textPrimary, modifier = Modifier.align(Alignment.CenterHorizontally))
                Options(R.string.theme_font, listOf("Sans", "Monospace", "Serif"), config.clockFont.ordinal) {
                    save(config.copy(font = ClockFont.entries[it]))
                }
                Options(R.string.theme_weight, listOf("Normal", "Medium", "Bold"), config.weight.ordinal) {
                    save(config.copy(weight = ClockWeight.entries[it]))
                }
                Options(R.string.theme_corners,
                    listOf(R.string.theme_sharp, R.string.theme_medium, R.string.theme_round).map { stringResource(it) },
                    config.corners?.ordinal
                ) { save(config.copy(corners = Corners.entries[it])) }
                ToggleSettingRow(
                    title = stringResource(R.string.theme_widgets),
                    subtitle = stringResource(R.string.theme_widgets_hint),
                    checked = config.widgetBase == null,
                    onCheckedChange = { save(config.copy(widgetBase = if (it) null else config.base)) }
                )
                config.widgetBase?.let { base ->
                    Options(R.string.theme_widget_base, bases, base.ordinal) {
                        save(config.copy(widgetBase = AppTheme.entries[it]))
                    }
                }
                PacerSecondaryButton(
                    text = stringResource(R.string.theme_restore),
                    onClick = { hex = current; save(CustomThemeConfig(config.base)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun Options(title: Int, choices: List<String>, selected: Int?, choose: (Int) -> Unit) {
    val colors = PacerTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(stringResource(title), style = PacerTheme.typography.caption, color = colors.textSecondary)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            choices.forEachIndexed { index, label ->
                val active = selected == index
                Surface(
                    onClick = { choose(index) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(PacerTheme.tokens.cornerRadius),
                    color = if (active) colors.accentSubtle else colors.background,
                    border = BorderStroke(1.dp, if (active) colors.accent else colors.border)
                ) {
                    Text(label, modifier = Modifier.padding(vertical = 10.dp, horizontal = 2.dp),
                        style = PacerTheme.typography.caption, textAlign = TextAlign.Center,
                        color = if (active) colors.accent else colors.textSecondary)
                }
            }
        }
    }
}
