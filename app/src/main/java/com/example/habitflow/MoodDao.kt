package com.example.habitflow

import androidx.room.*

@Dao
interface MoodDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMood(mood: MoodEntry)

    @Query("SELECT * FROM mood_table ORDER BY id DESC")
    suspend fun getAllMoods(): List<MoodEntry>

    @Query("SELECT * FROM mood_table ORDER BY id DESC LIMIT 1")
    suspend fun getLastMood(): MoodEntry?

    @Delete
    suspend fun deleteMood(mood: MoodEntry)

    @Update
    suspend fun updateMood(mood: MoodEntry)

    @Query("DELETE FROM mood_table")
    suspend fun clearAll()
}
