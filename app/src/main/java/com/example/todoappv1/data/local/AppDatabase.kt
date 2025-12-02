package com.example.todoappv1.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Task::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {

        // MIGRATIONS (SAFE, NON-DESTRUCTIVE)
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {

                // 1. Add subtitle column (if it wasn't present earlier)
                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN subtitle TEXT NOT NULL DEFAULT ''"
                )

                // 2. Add dateTime column (default 0 = no date selected yet)
                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN dateTime INTEGER NOT NULL DEFAULT 0"
                )

                // 3. Create index on dateTime
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_tasks_dateTime ON tasks(dateTime)"
                )
            }
        }
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "todo_database"
                )
                .addMigrations(MIGRATION_2_3)
                .build()

                INSTANCE = instance
                instance
            }
        }
    }
}