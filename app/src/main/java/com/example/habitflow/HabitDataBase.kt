package com.example.habitflow

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Habit::class, MoodEntry::class, HydrationRecord::class], // include both tables
    version = 3, // increment version since schema changed
    exportSchema = false
)
abstract class HabitDataBase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
    abstract fun moodDao(): MoodDao // add MoodDao

    abstract fun hydrationDao(): HydrationDao

    companion object {
        @Volatile
        private var INSTANCE: HabitDataBase? = null

        fun getDatabase(context: Context): HabitDataBase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HabitDataBase::class.java,
                    "habitflow_db" // unified database file
                )
                    // Optional: clear database if migration fails (good for development)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
