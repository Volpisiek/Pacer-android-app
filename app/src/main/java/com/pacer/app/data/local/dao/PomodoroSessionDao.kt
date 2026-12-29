package com.pacer.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.pacer.app.data.local.entity.PomodoroSessionEntity
import com.pacer.app.data.local.model.DailyActivitySummary
import kotlinx.coroutines.flow.Flow

@Dao
interface PomodoroSessionDao {
    @Insert
    suspend fun insert(session: PomodoroSessionEntity): Long

    @Query(
        """
        SELECT date_epoch_day,
               SUM(duration_minutes) AS total_minutes,
               COUNT(*) AS session_count
        FROM pomodoro_sessions
        WHERE date_epoch_day = :epochDay
        GROUP BY date_epoch_day
        """
    )
    fun observeDaySummary(epochDay: Long): Flow<DailyActivitySummary?>

    @Query(
        """
        SELECT date_epoch_day,
               SUM(duration_minutes) AS total_minutes,
               COUNT(*) AS session_count
        FROM pomodoro_sessions
        WHERE date_epoch_day = :epochDay
        GROUP BY date_epoch_day
        """
    )
    suspend fun getDaySummarySnapshot(epochDay: Long): DailyActivitySummary?

    @Query(
        """
        SELECT date_epoch_day,
               SUM(duration_minutes) AS total_minutes,
               COUNT(*) AS session_count
        FROM pomodoro_sessions
        WHERE date_epoch_day BETWEEN :startEpochDay AND :endEpochDay
        GROUP BY date_epoch_day
        ORDER BY date_epoch_day ASC
        """
    )
    fun observeActivityInRange(
        startEpochDay: Long,
        endEpochDay: Long
    ): Flow<List<DailyActivitySummary>>

    @Query(
        """
        SELECT * FROM pomodoro_sessions
        ORDER BY completed_at_millis DESC
        LIMIT :limit
        """
    )
    fun observeRecentSessions(limit: Int = 20): Flow<List<PomodoroSessionEntity>>
}
