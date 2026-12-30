package com.pacer.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.pacer.app.MainActivity
import com.pacer.app.PacerApplication
import com.pacer.app.R
import com.pacer.app.data.local.model.DailyActivitySummary
import com.pacer.app.ui.theme.PacerColors
import com.pacer.app.ui.theme.toPacerColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

private val TaskIdKey = ActionParameters.Key<Long>("pacer_widget_task_id")
private val shortDate = DateTimeFormatter.ofPattern("dd.MM")
private val weekday = DateTimeFormatter.ofPattern("EEE", Locale.forLanguageTag("pl"))

class PacerTasksWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = PacerTasksWidget()
}

class PacerStatsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = PacerStatsWidget()
}

class PacerTasksWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val container = (context.applicationContext as PacerApplication).container
        val data = combine(
            container.preferencesRepository.preferencesFlow,
            container.taskRepository.observeAllTasks()
        ) { prefs, tasks ->
            prefs.selectedTheme.toPacerColors() to tasks.asSequence().filterNot { it.isCompleted }.take(8).toList()
        }
        val initial = data.first()
        provideContent {
            val (colors, tasks) = data.collectAsState(initial).value
            val today = LocalDate.now().toEpochDay()
            val ctx = LocalContext.current
            Column(GlanceModifier.fillMaxSize().background(ColorProvider(colors.background)).padding(12.dp)) {
                WidgetHeader(colors, ctx.getString(R.string.widget_tasks_header))
                if (tasks.isEmpty()) {
                    Text(ctx.getString(R.string.widget_no_tasks), style = colors.caption())
                } else {
                    LazyColumn(GlanceModifier.fillMaxWidth().defaultWeight()) {
                        items(tasks, itemId = { it.id }) { task ->
                            Row(
                                GlanceModifier.fillMaxWidth().clickable(
                                    actionRunCallback<CompleteWidgetTaskAction>(
                                        actionParametersOf(TaskIdKey to task.id)
                                    )
                                ).padding(vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("□", style = TextStyle(color = ColorProvider(colors.accent), fontSize = 20.sp))
                                Spacer(GlanceModifier.width(10.dp))
                                Column(GlanceModifier.defaultWeight()) {
                                    Text(task.title, style = TextStyle(
                                        color = ColorProvider(colors.textPrimary), fontSize = 14.sp
                                    ), maxLines = 1)
                                    Text(ctx.deadline(task.dueDateEpochDay, today), style = colors.caption())
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun Context.deadline(day: Long?, today: Long) = when {
    day == null -> getString(R.string.tasks_due_none)
    day < today -> getString(R.string.widget_overdue)
    day == today -> getString(R.string.tasks_due_today)
    day == today + 1 -> getString(R.string.tasks_due_tomorrow)
    else -> shortDate.format(LocalDate.ofEpochDay(day))
}

class CompleteWidgetTaskAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = parameters[TaskIdKey] ?: return
        val container = (context.applicationContext as PacerApplication).container
        container.taskRepository.setTaskCompleted(id, true)
        PacerTasksWidget().updateAll(context.applicationContext)
    }
}

class PacerStatsWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val container = (context.applicationContext as PacerApplication).container
        val today = LocalDate.now().toEpochDay()
        val data = combine(
            container.preferencesRepository.preferencesFlow,
            // Include older days so a streak can extend beyond the chart.
            container.sessionRepository.observeActivityRange(LocalDate.MIN.toEpochDay(), today)
        ) { prefs, days ->
            prefs.selectedTheme.toPacerColors() to days.associateBy { it.dateEpochDay }
        }
        val initial = data.first()
        provideContent {
            val (colors, activity) = data.collectAsState(initial).value
            StatsContent(colors, activity, today)
        }
    }
}

internal fun currentStreak(days: Set<Long>, today: Long): Int {
    val end = if (today in days) today else today - 1
    var count = 0
    while (end - count in days) count++
    return count
}

@Composable
private fun StatsContent(colors: PacerColors, activity: Map<Long, DailyActivitySummary>, today: Long) {
    val ctx = LocalContext.current
    val summary = activity[today]
    val week = (today - 6..today).map { activity[it]?.totalMinutes ?: 0 }
    val peak = week.max().coerceAtLeast(1)
    val digits = TextStyle(color = ColorProvider(colors.textPrimary), fontFamily = FontFamily.Monospace, fontSize = 11.sp)
    Column(GlanceModifier.fillMaxSize().background(ColorProvider(colors.background)).padding(12.dp)) {
        WidgetHeader(colors, ctx.getString(R.string.widget_streak, currentStreak(activity.keys, today)))
        Text(
            ctx.getString(R.string.widget_today_progress, summary?.totalMinutes ?: 0, summary?.sessionCount ?: 0),
            style = TextStyle(color = ColorProvider(colors.textPrimary), fontFamily = FontFamily.Monospace, fontSize = 14.sp)
        )
        Spacer(GlanceModifier.height(8.dp))
        Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            week.forEachIndexed { index, minutes ->
                Column(GlanceModifier.defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(minutes.toString(), style = digits)
                    Spacer(GlanceModifier.height(3.dp))
                    Box(GlanceModifier.width(14.dp).height((1 + 29f * minutes / peak).dp)
                        .background(ColorProvider(if (minutes > 0) colors.accent else colors.border))) {}
                    Text(weekday.format(LocalDate.ofEpochDay(today - 6 + index)).trimEnd('.'), style = colors.caption())
                }
            }
        }
    }
}

private fun PacerColors.caption() = TextStyle(color = ColorProvider(textSecondary), fontSize = 11.sp)

@Composable
private fun WidgetHeader(colors: PacerColors, label: String) {
    Row(GlanceModifier.fillMaxWidth().clickable(actionStartActivity<MainActivity>())) {
        Text(LocalContext.current.getString(R.string.brand_wordmark), style = TextStyle(
            color = ColorProvider(colors.accent), fontSize = 11.sp, fontWeight = FontWeight.Bold
        ))
        Spacer(GlanceModifier.defaultWeight())
        Text(label, style = colors.caption())
    }
    Spacer(GlanceModifier.height(8.dp))
}

object PacerWidgetUpdater {
    suspend fun refreshAll(context: Context) {
        for (widget in listOf(PacerTasksWidget(), PacerStatsWidget())) {
            try {
                widget.updateAll(context.applicationContext)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("PacerWidgets", "Cannot refresh ${widget.javaClass.simpleName}", e)
            }
        }
    }
}
