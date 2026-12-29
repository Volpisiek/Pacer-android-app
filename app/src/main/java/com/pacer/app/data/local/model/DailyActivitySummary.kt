package com.pacer.app.data.local.model

import androidx.room.ColumnInfo

data class DailyActivitySummary(
    @ColumnInfo(name = "date_epoch_day")
    val dateEpochDay: Long,
    @ColumnInfo(name = "total_minutes")
    val totalMinutes: Int,
    @ColumnInfo(name = "session_count")
    val sessionCount: Int
)
