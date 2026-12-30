package com.pacer.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pacer.app.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query(
        """
        SELECT * FROM tasks
        ORDER BY is_completed ASC,
                 CASE WHEN due_date_epoch_day IS NULL THEN 1 ELSE 0 END ASC,
                 due_date_epoch_day ASC,
                 created_at_millis DESC
        """
    )
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE due_date_epoch_day = :epochDay
           OR (due_date_epoch_day < :epochDay AND is_completed = 0)
        ORDER BY is_completed ASC,
                 CASE WHEN due_date_epoch_day IS NULL THEN 1 ELSE 0 END ASC,
                 due_date_epoch_day ASC,
                 created_at_millis DESC
        """
    )
    fun observeTasksForDay(epochDay: Long): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE due_date_epoch_day = :epochDay
           OR (due_date_epoch_day < :epochDay AND is_completed = 0)
        ORDER BY is_completed ASC,
                 CASE WHEN due_date_epoch_day IS NULL THEN 1 ELSE 0 END ASC,
                 due_date_epoch_day ASC,
                 created_at_millis DESC
        """
    )
    suspend fun getTasksForDaySnapshot(epochDay: Long): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCalendarTasks(tasks: List<TaskEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity): Long

    @Query(
        """
        UPDATE tasks
        SET is_completed = :isCompleted,
            completed_at_millis = :completedAtMillis
        WHERE id = :taskId
        """
    )
    suspend fun updateCompletion(
        taskId: Long,
        isCompleted: Boolean,
        completedAtMillis: Long?
    )

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteById(taskId: Long)
}
