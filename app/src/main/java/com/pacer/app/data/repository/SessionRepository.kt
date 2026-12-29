package com.pacer.app.data.repository

import com.pacer.app.data.local.dao.PomodoroSessionDao
import com.pacer.app.data.local.entity.PomodoroSessionEntity
import com.pacer.app.data.local.model.DailyActivitySummary
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface SessionRepository {
    fun observeTodaySummary(
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): Flow<DailyActivitySummary>

    suspend fun getTodaySummarySnapshot(
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): DailyActivitySummary

    fun observeActivityRange(
        startEpochDay: Long,
        endEpochDay: Long
    ): Flow<List<DailyActivitySummary>>

    fun observeRecentSessions(limit: Int = 20): Flow<List<PomodoroSessionEntity>>

    suspend fun recordCompletedFocusSession(
        durationMinutes: Int,
        focusMinutesTarget: Int,
        breakMinutesTarget: Int,
        completedAtMillis: Long = System.currentTimeMillis(),
        dateEpochDay: Long = LocalDate.now().toEpochDay()
    )
}

class OfflineSessionRepository(
    private val sessionDao: PomodoroSessionDao
) : SessionRepository {
    override fun observeTodaySummary(todayEpochDay: Long): Flow<DailyActivitySummary> =
        sessionDao.observeDaySummary(todayEpochDay).map { summary ->
            summary ?: DailyActivitySummary(
                dateEpochDay = todayEpochDay,
                totalMinutes = 0,
                sessionCount = 0
            )
        }

    override suspend fun getTodaySummarySnapshot(todayEpochDay: Long): DailyActivitySummary =
        sessionDao.getDaySummarySnapshot(todayEpochDay) ?: DailyActivitySummary(
            dateEpochDay = todayEpochDay,
            totalMinutes = 0,
            sessionCount = 0
        )

    override fun observeActivityRange(
        startEpochDay: Long,
        endEpochDay: Long
    ): Flow<List<DailyActivitySummary>> =
        sessionDao.observeActivityInRange(startEpochDay, endEpochDay)

    override fun observeRecentSessions(limit: Int): Flow<List<PomodoroSessionEntity>> =
        sessionDao.observeRecentSessions(limit)

    override suspend fun recordCompletedFocusSession(
        durationMinutes: Int,
        focusMinutesTarget: Int,
        breakMinutesTarget: Int,
        completedAtMillis: Long,
        dateEpochDay: Long
    ) {
        if (durationMinutes <= 0) return

        sessionDao.insert(
            PomodoroSessionEntity(
                dateEpochDay = dateEpochDay,
                completedAtMillis = completedAtMillis,
                durationMinutes = durationMinutes,
                focusMinutesTarget = focusMinutesTarget,
                breakMinutesTarget = breakMinutesTarget
            )
        )
    }
}
