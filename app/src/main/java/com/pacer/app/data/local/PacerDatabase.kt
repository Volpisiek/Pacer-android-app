package com.pacer.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pacer.app.data.local.dao.PomodoroSessionDao
import com.pacer.app.data.local.dao.TaskDao
import com.pacer.app.data.local.entity.PomodoroSessionEntity
import com.pacer.app.data.local.entity.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        PomodoroSessionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PacerDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun pomodoroSessionDao(): PomodoroSessionDao

    companion object {
        private const val DATABASE_NAME = "pacer.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN calendar_key TEXT")
                db.execSQL("ALTER TABLE tasks ADD COLUMN description TEXT")
                db.execSQL("CREATE UNIQUE INDEX index_tasks_calendar_key ON tasks(calendar_key)")
            }
        }

        fun create(context: Context): PacerDatabase = Room.databaseBuilder(
            context.applicationContext,
            PacerDatabase::class.java,
            DATABASE_NAME
        ).addMigrations(MIGRATION_1_2).build()
    }
}
