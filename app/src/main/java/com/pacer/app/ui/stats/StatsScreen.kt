package com.pacer.app.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pacer.app.R
import com.pacer.app.data.local.entity.PomodoroSessionEntity
import com.pacer.app.data.local.model.DailyActivitySummary
import com.pacer.app.data.model.AppTheme
import com.pacer.app.ui.components.PacerCard
import com.pacer.app.ui.components.PacerSectionHeader
import com.pacer.app.ui.theme.PacerTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private const val ACTIVITY_WEEKS = 12
private const val DAYS_PER_WEEK = 7
private val FULL_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private val SESSION_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM • HH:mm")

@Composable
fun StatsScreen(
    todaySummary: DailyActivitySummary,
    activityRange: List<DailyActivitySummary>,
    recentSessions: List<PomodoroSessionEntity>,
    todayEpochDay: Long = LocalDate.now().toEpochDay(),
    modifier: Modifier = Modifier
) {
    val colors = PacerTheme.colors
    val typography = PacerTheme.typography
    val activityByDay = remember(activityRange) {
        activityRange.associateBy { it.dateEpochDay }
    }
    val activeDaysCount = remember(activityRange) {
        activityRange.count { it.totalMinutes > 0 }
    }
    var selectedEpochDay by remember(todayEpochDay) { mutableLongStateOf(todayEpochDay) }

    val gridStartEpochDay = remember(todayEpochDay) {
        val todayDate = LocalDate.ofEpochDay(todayEpochDay)
        val mondayOfCurrentWeek = todayDate.minusDays((todayDate.dayOfWeek.value - 1).toLong())
        mondayOfCurrentWeek.minusWeeks((ACTIVITY_WEEKS - 1).toLong()).toEpochDay()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PacerSectionHeader(
            label = stringResource(R.string.stats_section_label),
            title = stringResource(R.string.stats_title)
        )

        PacerCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatColumn(
                    value = todaySummary.totalMinutes.toString(),
                    label = stringResource(R.string.stats_today_minutes),
                    modifier = Modifier.weight(1f)
                )
                StatColumn(
                    value = todaySummary.sessionCount.toString(),
                    label = stringResource(R.string.stats_today_sessions),
                    modifier = Modifier.weight(1f)
                )
                StatColumn(
                    value = activeDaysCount.toString(),
                    label = stringResource(R.string.stats_active_days_12w),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        PacerCard {
            Text(
                text = stringResource(R.string.stats_grid_title),
                style = typography.bodyNumeric,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.stats_grid_subtitle),
                style = typography.caption,
                color = colors.textSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Column(
                    modifier = Modifier.width(20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (dayOfWeekIndex in 0 until DAYS_PER_WEEK) {
                        val label = when (dayOfWeekIndex) {
                            0 -> stringResource(R.string.stats_weekday_mon)
                            2 -> stringResource(R.string.stats_weekday_wed)
                            4 -> stringResource(R.string.stats_weekday_fri)
                            else -> ""
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = label,
                                style = typography.caption,
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                for (week in 0 until ACTIVITY_WEEKS) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (dayOfWeekIndex in 0 until DAYS_PER_WEEK) {
                            val cellEpochDay = gridStartEpochDay + (week * DAYS_PER_WEEK) + dayOfWeekIndex
                            val isFuture = cellEpochDay > todayEpochDay
                            val minutes = activityByDay[cellEpochDay]?.totalMinutes ?: 0
                            val isSelected = cellEpochDay == selectedEpochDay

                            if (isFuture) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .background(
                                            color = activityCellColor(
                                                minutes = minutes,
                                                emptyColor = colors.surfaceSubtle,
                                                accent = colors.accent
                                            ),
                                            shape = RoundedCornerShape(3.dp)
                                        )
                                        .then(
                                            if (isSelected) {
                                                Modifier.border(
                                                    width = 1.5.dp,
                                                    color = colors.textPrimary,
                                                    shape = RoundedCornerShape(3.dp)
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable { selectedEpochDay = cellEpochDay }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val selectedSummary = activityByDay[selectedEpochDay]
            val formattedSelectedDate = LocalDate.ofEpochDay(selectedEpochDay).format(FULL_DATE_FORMATTER)
            Text(
                text = if (selectedSummary != null && selectedSummary.totalMinutes > 0) {
                    stringResource(
                        R.string.stats_day_detail,
                        formattedSelectedDate,
                        selectedSummary.totalMinutes,
                        selectedSummary.sessionCount
                    )
                } else {
                    stringResource(R.string.stats_day_empty, formattedSelectedDate)
                },
                style = typography.caption,
                color = colors.textSecondary
            )
        }

        PacerCard {
            Text(
                text = stringResource(R.string.stats_recent_title),
                style = typography.bodyNumeric,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (recentSessions.isEmpty()) {
                Text(
                    text = stringResource(R.string.stats_recent_empty),
                    style = typography.caption,
                    color = colors.textSecondary
                )
            } else {
                val zoneId = remember { ZoneId.systemDefault() }
                recentSessions.forEachIndexed { index, session ->
                    val timestamp = Instant.ofEpochMilli(session.completedAtMillis)
                        .atZone(zoneId)
                        .format(SESSION_TIME_FORMATTER)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = timestamp,
                            style = typography.caption,
                            color = colors.textSecondary
                        )
                        Text(
                            text = stringResource(R.string.stats_minutes_short, session.durationMinutes),
                            style = typography.bodyNumeric,
                            color = colors.textPrimary
                        )
                    }

                    if (index < recentSessions.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = colors.border)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = value,
            style = PacerTheme.typography.statValue,
            color = PacerTheme.colors.textPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = PacerTheme.typography.caption,
            color = PacerTheme.colors.textSecondary
        )
    }
}

private fun activityCellColor(
    minutes: Int,
    emptyColor: Color,
    accent: Color
): Color = when {
    minutes <= 0 -> emptyColor
    minutes < 25 -> accent.copy(alpha = 0.35f)
    minutes < 60 -> accent.copy(alpha = 0.68f)
    else -> accent
}

private fun previewStatsData(todayEpochDay: Long): Pair<List<DailyActivitySummary>, List<PomodoroSessionEntity>> {
    val activity = listOf(
        0 to 75, 1 to 50, 3 to 25, 6 to 50, 8 to 20, 10 to 75, 11 to 25,
        14 to 50, 17 to 100, 19 to 25, 22 to 50, 26 to 25, 31 to 75,
        35 to 50, 42 to 25, 49 to 50, 56 to 75, 63 to 25, 70 to 50
    ).map { (daysAgo, minutes) ->
        DailyActivitySummary(
            dateEpochDay = todayEpochDay - daysAgo.toLong(),
            totalMinutes = minutes,
            sessionCount = (minutes / 25).coerceAtLeast(1)
        )
    }

    val now = System.currentTimeMillis()
    val sessions = listOf(
        PomodoroSessionEntity(1L, todayEpochDay, now - 15 * 60_000L, 25, 25, 5),
        PomodoroSessionEntity(2L, todayEpochDay, now - 60 * 60_000L, 50, 50, 10),
        PomodoroSessionEntity(3L, todayEpochDay - 1L, now - 24 * 60 * 60_000L, 25, 25, 5)
    )
    return activity to sessions
}

@Composable
private fun StatsPreviewContent(theme: AppTheme) {
    val today = LocalDate.now().toEpochDay()
    val (activity, sessions) = remember(today) { previewStatsData(today) }

    PacerTheme(theme = theme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PacerTheme.colors.background)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            StatsScreen(
                todaySummary = DailyActivitySummary(today, totalMinutes = 75, sessionCount = 3),
                activityRange = activity,
                recentSessions = sessions,
                todayEpochDay = today
            )
        }
    }
}

@Preview(name = "Stats — Paper", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun StatsScreenPaperPreview() = StatsPreviewContent(AppTheme.PAPER)

@Preview(name = "Stats — Analog", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun StatsScreenAnalogPreview() = StatsPreviewContent(AppTheme.ANALOG)

@Preview(name = "Stats — Dark OLED", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun StatsScreenDarkOledPreview() = StatsPreviewContent(AppTheme.DARK_OLED)
