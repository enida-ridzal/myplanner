package com.example.myplanner.data

import android.content.Context
import androidx.room.*
import java.time.LocalDate




// --- Room Database ---
@Database(entities = [TaskEntity::class], version = 2) // increment version
@TypeConverters(Converters::class)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: TaskDatabase? = null

        fun getDatabase(context: Context): TaskDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TaskDatabase::class.java,
                    "task_database"
                )
                    .fallbackToDestructiveMigration() // <- allows schema changes without crash
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
