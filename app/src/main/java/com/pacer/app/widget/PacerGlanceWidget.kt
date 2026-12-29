package com.pacer.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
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
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.pacer.app.MainActivity
import com.pacer.app.PacerApplication
import com.pacer.app.R
import com.pacer.app.data.local.entity.TaskEntity
import com.pacer.app.data.local.model.DailyActivitySummary
import com.pacer.app.data.model.AppTheme
import com.pacer.app.ui.theme.toPacerColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private val TaskIdKey = ActionParameters.Key<Long>("pacer_widget_task_id")
private val NextCompletedKey = ActionParameters.Key<Boolean>("pacer_widget_next_completed")

class PacerGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val container = (context.applicationContext as PacerApplication).container
        val snapshot = withContext(Dispatchers.IO) {
            val prefs = container.preferencesRepository.preferencesFlow.first()
            val summary = container.sessionRepository.getTodaySummarySnapshot()
            val tasks = container.taskRepository.getTodayTasksSnapshot().take(MAX_WIDGET_TASKS)
            WidgetSnapshot(
                theme = prefs.selectedTheme,
                todaySummary = summary,
                todayTasks = tasks
            )
        }

        provideContent {
            PacerWidgetContent(snapshot = snapshot)
        }
    }

    private companion object {
        const val MAX_WIDGET_TASKS = 5
    }
}

private data class WidgetSnapshot(
    val theme: AppTheme,
    val todaySummary: DailyActivitySummary,
    val todayTasks: List<TaskEntity>
)

@Composable
private fun PacerWidgetContent(snapshot: WidgetSnapshot) {
    val context = LocalContext.current
    val palette = snapshot.theme.toPacerColors()

    val bgColor = ColorProvider(palette.background)
    val surfaceColor = ColorProvider(palette.surface)
    val borderColor = ColorProvider(palette.border)
    val textPrimary = ColorProvider(palette.textPrimary)
    val textSecondary = ColorProvider(palette.textSecondary)
    val accent = ColorProvider(palette.accent)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bgColor)
            .padding(14.dp)
    ) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = context.getString(R.string.brand_wordmark),
                style = TextStyle(
                    color = accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = context.getString(
                    R.string.widget_today_progress,
                    snapshot.todaySummary.totalMinutes,
                    snapshot.todaySummary.sessionCount
                ),
                style = TextStyle(
                    color = textSecondary,
                    fontSize = 11.sp
                ),
                maxLines = 1
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(1.dp)
                .background(borderColor)
        ) {}

        Spacer(modifier = GlanceModifier.height(8.dp))

        Text(
            text = context.getString(R.string.widget_tasks_header),
            style = TextStyle(
                color = textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        )

        Spacer(modifier = GlanceModifier.height(6.dp))

        if (snapshot.todayTasks.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(surfaceColor)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .clickable(actionStartActivity<MainActivity>())
            ) {
                Text(
                    text = context.getString(R.string.widget_no_tasks),
                    style = TextStyle(
                        color = textSecondary,
                        fontSize = 12.sp
                    ),
                    maxLines = 2
                )
            }
        } else {
            snapshot.todayTasks.forEachIndexed { index, task ->
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable(
                            actionRunCallback<ToggleWidgetTaskAction>(
                                actionParametersOf(
                                    TaskIdKey to task.id,
                                    NextCompletedKey to !task.isCompleted
                                )
                            )
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (task.isCompleted) "■" else "□",
                        style = TextStyle(
                            color = if (task.isCompleted) accent else textSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    Text(
                        text = task.title,
                        style = TextStyle(
                            color = if (task.isCompleted) textSecondary else textPrimary,
                            fontSize = 13.sp,
                            textDecoration = if (task.isCompleted) {
                                TextDecoration.LineThrough
                            } else {
                                TextDecoration.None
                            }
                        ),
                        maxLines = 1
                    )
                }

                if (index < snapshot.todayTasks.lastIndex) {
                    Box(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(surfaceColor)
                    ) {}
                }
            }
        }
    }
}

class ToggleWidgetTaskAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[TaskIdKey] ?: return
        val nextCompleted = parameters[NextCompletedKey] ?: return
        val container = (context.applicationContext as PacerApplication).container

        withContext(Dispatchers.IO) {
            container.taskRepository.setTaskCompleted(taskId = taskId, completed = nextCompleted)
        }
        PacerGlanceWidget().updateAll(context.applicationContext)
    }
}

class PacerGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PacerGlanceWidget()
}

object PacerWidgetUpdater {
    suspend fun refreshAll(context: Context) {
        runCatching {
            PacerGlanceWidget().updateAll(context.applicationContext)
        }
    }
}
