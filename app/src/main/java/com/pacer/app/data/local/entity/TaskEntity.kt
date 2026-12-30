package com.pacer.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    indices = [
        Index(value = ["is_completed", "due_date_epoch_day"]),
        Index(value = ["calendar_key"], unique = true)
    ]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    @ColumnInfo(name = "due_date_epoch_day")
    val dueDateEpochDay: Long? = null,
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,
    @ColumnInfo(name = "created_at_millis")
    val createdAtMillis: Long,
    @ColumnInfo(name = "completed_at_millis")
    val completedAtMillis: Long? = null,
    @ColumnInfo(name = "calendar_key")
    val calendarKey: String? = null,
    val description: String? = null
)
