package com.pacer.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.pacer.app.data.local.dao.PomodoroSessionDao
import com.pacer.app.data.local.dao.TaskDao
import com.pacer.app.data.local.entity.PomodoroSessionEntity
import com.pacer.app.data.local.entity.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        PomodoroSessionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PacerDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun pomodoroSessionDao(): PomodoroSessionDao

    companion object {
        private const val DATABASE_NAME = "pacer.db"

        fun create(context: Context): PacerDatabase = Room.databaseBuilder(
            context.applicationContext,
            PacerDatabase::class.java,
            DATABASE_NAME
        ).build()
    }
}
