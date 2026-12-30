package com.pacer.app.data.repository

import com.pacer.app.data.calendar.CalendarEvent
import com.pacer.app.data.local.dao.TaskDao
import com.pacer.app.data.local.entity.TaskEntity
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeAllTasks(): Flow<List<TaskEntity>>
    fun observeTodayTasks(todayEpochDay: Long = LocalDate.now().toEpochDay()): Flow<List<TaskEntity>>
    suspend fun getTodayTasksSnapshot(todayEpochDay: Long = LocalDate.now().toEpochDay()): List<TaskEntity>
    suspend fun importCalendar(events: List<CalendarEvent>): Int
    suspend fun addTask(title: String, dueDateEpochDay: Long?): Long?
    suspend fun setTaskCompleted(taskId: Long, completed: Boolean)
    suspend fun deleteTask(taskId: Long)
}

class OfflineTaskRepository(
    private val taskDao: TaskDao
) : TaskRepository {
    override fun observeAllTasks(): Flow<List<TaskEntity>> = taskDao.observeAllTasks()

    override fun observeTodayTasks(todayEpochDay: Long): Flow<List<TaskEntity>> =
        taskDao.observeTasksForDay(todayEpochDay)

    override suspend fun getTodayTasksSnapshot(todayEpochDay: Long): List<TaskEntity> =
        taskDao.getTasksForDaySnapshot(todayEpochDay)

    override suspend fun importCalendar(events: List<CalendarEvent>): Int {
        val now = System.currentTimeMillis()
        val rows = events.map {
            TaskEntity(
                title = it.title,
                dueDateEpochDay = it.date.toEpochDay(),
                createdAtMillis = now,
                calendarKey = it.key,
                description = it.description
            )
        }
        return taskDao.insertCalendarTasks(rows).count { it != -1L }
    }

    override suspend fun addTask(title: String, dueDateEpochDay: Long?): Long? {
        val cleanedTitle = title.trim()
        if (cleanedTitle.isEmpty()) return null

        return taskDao.insert(
            TaskEntity(
                title = cleanedTitle,
                dueDateEpochDay = dueDateEpochDay,
                isCompleted = false,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    override suspend fun setTaskCompleted(taskId: Long, completed: Boolean) {
        val completedAt = if (completed) System.currentTimeMillis() else null
        taskDao.updateCompletion(
            taskId = taskId,
            isCompleted = completed,
            completedAtMillis = completedAt
        )
    }

    override suspend fun deleteTask(taskId: Long) {
        taskDao.deleteById(taskId)
    }
}
