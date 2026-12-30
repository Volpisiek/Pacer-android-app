package com.pacer.app.ui.tasks

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pacer.app.R
import com.pacer.app.data.local.entity.TaskEntity
import com.pacer.app.data.model.AppTheme
import com.pacer.app.ui.components.PacerCard
import com.pacer.app.ui.components.PacerCheckboxBox
import com.pacer.app.ui.components.PacerPrimaryButton
import com.pacer.app.ui.components.PacerSectionHeader
import com.pacer.app.ui.theme.PacerTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val FULL_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    tasks: List<TaskEntity>,
    onAddTask: (title: String, dueDateEpochDay: Long?) -> Unit,
    onToggleTask: (taskId: Long, completed: Boolean) -> Unit,
    onDeleteTask: (taskId: Long) -> Unit,
    modifier: Modifier = Modifier,
    onImportCalendar: () -> Unit = {}
) {
    val colors = PacerTheme.colors
    val typography = PacerTheme.typography
    val todayEpochDay = remember { LocalDate.now().toEpochDay() }
    val tomorrowEpochDay = todayEpochDay + 1L

    var taskTitle by remember { mutableStateOf("") }
    var selectedDueEpochDay by remember { mutableStateOf<Long?>(todayEpochDay) }
    var showDatePicker by remember { mutableStateOf(false) }

    val submitTask: () -> Unit = {
        val trimmed = taskTitle.trim()
        if (trimmed.isNotEmpty()) {
            onAddTask(trimmed, selectedDueEpochDay)
            taskTitle = ""
        }
    }

    val activeTasks = remember(tasks) { tasks.filterNot { it.isCompleted } }
    val completedTasks = remember(tasks) { tasks.filter { it.isCompleted } }

    Column(modifier = modifier.fillMaxSize()) {
        PacerSectionHeader(
            label = stringResource(R.string.tasks_section_label),
            title = stringResource(R.string.tasks_title)
        )

        TextButton(onClick = onImportCalendar, modifier = Modifier.align(Alignment.End)) {
            Text(stringResource(R.string.calendar_import), style = typography.caption, color = colors.accent)
        }

        PacerCard {
            OutlinedTextField(
                value = taskTitle,
                onValueChange = { taskTitle = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = stringResource(R.string.tasks_input_placeholder),
                        style = typography.body,
                        color = colors.textSecondary
                    )
                },
                singleLine = true,
                textStyle = typography.body,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitTask() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.border,
                    focusedContainerColor = colors.background,
                    unfocusedContainerColor = colors.background,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    cursorColor = colors.accent
                ),
                shape = RoundedCornerShape(PacerTheme.tokens.cornerRadius)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DateChip(
                    text = stringResource(R.string.tasks_due_today),
                    selected = selectedDueEpochDay == todayEpochDay,
                    onClick = { selectedDueEpochDay = todayEpochDay }
                )
                DateChip(
                    text = stringResource(R.string.tasks_due_tomorrow),
                    selected = selectedDueEpochDay == tomorrowEpochDay,
                    onClick = { selectedDueEpochDay = tomorrowEpochDay }
                )
                val isCustomDate = selectedDueEpochDay != null &&
                    selectedDueEpochDay != todayEpochDay &&
                    selectedDueEpochDay != tomorrowEpochDay
                DateChip(
                    text = stringResource(R.string.tasks_due_pick),
                    selected = isCustomDate,
                    onClick = { showDatePicker = true }
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                val exactDate = selectedDueEpochDay?.let { LocalDate.ofEpochDay(it).format(FULL_DATE) }
                Text(
                    text = exactDate?.let { stringResource(R.string.task_deadline, it) }
                        ?: stringResource(R.string.tasks_due_none),
                    style = typography.caption,
                    color = colors.textSecondary,
                    modifier = Modifier.clickable { showDatePicker = true }.padding(vertical = 6.dp)
                )
                if (selectedDueEpochDay != null) {
                    val clearCd = stringResource(R.string.tasks_due_clear)
                    Text(
                        text = "×",
                        style = typography.bodyNumeric,
                        color = colors.textSecondary,
                        modifier = Modifier
                            .semantics { contentDescription = clearCd }
                            .clickable { selectedDueEpochDay = null }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            PacerPrimaryButton(
                text = stringResource(R.string.tasks_add_button),
                onClick = submitTask,
                enabled = taskTitle.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (tasks.isEmpty()) {
            PacerCard(backgroundColor = colors.background) {
                Text(
                    text = stringResource(R.string.tasks_empty_title),
                    style = typography.bodyNumeric,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.tasks_empty_subtitle),
                    style = typography.caption,
                    color = colors.textSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = activeTasks, key = { it.id }) { task ->
                    TaskRow(
                        task = task,
                        todayEpochDay = todayEpochDay,
                        onToggle = { onToggleTask(task.id, !task.isCompleted) },
                        onDelete = { onDeleteTask(task.id) }
                    )
                }

                if (completedTasks.isNotEmpty()) {
                    item(key = "completed_header") {
                        Text(
                            text = stringResource(R.string.tasks_completed_section, completedTasks.size),
                            style = typography.sectionLabel,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(top = 12.dp, bottom = 2.dp)
                        )
                    }

                    items(items = completedTasks, key = { it.id }) { task ->
                        TaskRow(
                            task = task,
                            todayEpochDay = todayEpochDay,
                            onToggle = { onToggleTask(task.id, !task.isCompleted) },
                            onDelete = { onDeleteTask(task.id) }
                        )
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = (selectedDueEpochDay ?: todayEpochDay)
            .let { LocalDate.ofEpochDay(it).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            colors = DatePickerDefaults.colors(containerColor = colors.background),
            confirmButton = {
                TextButton(
                    onClick = {
                        val pickedMillis = datePickerState.selectedDateMillis
                        if (pickedMillis != null) {
                            selectedDueEpochDay = Instant.ofEpochMilli(pickedMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toEpochDay()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(
                        text = stringResource(R.string.tasks_date_picker_confirm),
                        style = typography.bodyNumeric,
                        color = colors.accent
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(
                        text = stringResource(R.string.tasks_date_picker_cancel),
                        style = typography.bodyNumeric,
                        color = colors.textSecondary
                    )
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = colors.background,
                    selectedDayContainerColor = colors.accentFill,
                    selectedDayContentColor = colors.onAccent,
                    todayDateBorderColor = colors.accent,
                    todayContentColor = colors.accent
                )
            )
        }
    }
}

@Composable
private fun DateChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = PacerTheme.colors
    val tokens = PacerTheme.tokens
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(tokens.cornerRadius),
        color = if (selected) colors.accentSubtle else colors.background,
        border = BorderStroke(
            width = tokens.borderWidth,
            color = if (selected) colors.accent else colors.border
        ),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Text(
            text = text,
            style = PacerTheme.typography.caption,
            color = if (selected) colors.accent else colors.textSecondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun TaskRow(
    task: TaskEntity,
    todayEpochDay: Long,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = PacerTheme.colors
    val tokens = PacerTheme.tokens
    val shape = RoundedCornerShape(tokens.cornerRadius)
    val deleteCd = stringResource(R.string.tasks_delete_cd)

    val dueLabel = task.dueDateEpochDay?.let { due ->
        val date = LocalDate.ofEpochDay(due).format(FULL_DATE)
        val label = when (due) {
            todayEpochDay -> stringResource(R.string.tasks_due_today) + " · " + date
            todayEpochDay + 1L -> stringResource(R.string.tasks_due_tomorrow) + " · " + date
            else -> date
        }
        if (task.calendarKey != null) stringResource(R.string.calendar_source, label) else label
    }
    val isOverdue = !task.isCompleted && task.dueDateEpochDay != null && task.dueDateEpochDay < todayEpochDay

    Surface(
        onClick = onToggle,
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = colors.surface,
        border = BorderStroke(width = tokens.borderWidth, color = colors.border),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PacerCheckboxBox(checked = task.isCompleted)

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = PacerTheme.typography.body,
                    color = if (task.isCompleted) colors.textSecondary else colors.textPrimary,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                task.description?.let {
                    Text(it, style = PacerTheme.typography.caption, color = colors.textSecondary,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                if (dueLabel != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dueLabel,
                        style = PacerTheme.typography.caption,
                        color = if (isOverdue) colors.accent else colors.textSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .semantics { contentDescription = deleteCd }
                    .clickable(onClick = onDelete)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "×",
                    style = PacerTheme.typography.bodyNumeric,
                    color = colors.textSecondary
                )
            }
        }
    }
}

private fun previewTasks(): List<TaskEntity> {
    val today = LocalDate.now().toEpochDay()
    return listOf(
        TaskEntity(
            id = 1L,
            title = "Powtórzyć notatki z wykładu",
            dueDateEpochDay = today - 1L,
            isCompleted = false,
            createdAtMillis = 1L
        ),
        TaskEntity(
            id = 2L,
            title = "Napisać konspekt prezentacji",
            dueDateEpochDay = today,
            isCompleted = false,
            createdAtMillis = 2L
        ),
        TaskEntity(
            id = 3L,
            title = "Przeczytać 20 stron książki",
            dueDateEpochDay = today + 1L,
            isCompleted = false,
            createdAtMillis = 3L
        ),
        TaskEntity(
            id = 4L,
            title = "Uporządkować biurko",
            dueDateEpochDay = today,
            isCompleted = true,
            createdAtMillis = 4L,
            completedAtMillis = 5L
        )
    )
}

@Composable
private fun TasksPreviewContent(theme: AppTheme) {
    PacerTheme(theme = theme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PacerTheme.colors.background)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            TasksScreen(
                tasks = previewTasks(),
                onAddTask = { _, _ -> },
                onToggleTask = { _, _ -> },
                onDeleteTask = {}
            )
        }
    }
}

@Preview(name = "Tasks — Paper", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun TasksScreenPaperPreview() = TasksPreviewContent(AppTheme.PAPER)

@Preview(name = "Tasks — Analog", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun TasksScreenAnalogPreview() = TasksPreviewContent(AppTheme.ANALOG)

@Preview(name = "Tasks — Dark OLED", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun TasksScreenDarkOledPreview() = TasksPreviewContent(AppTheme.DARK_OLED)
