package com.example.habitflow

import androidx.room.*

@Dao
interface HydrationDao {

    @Query("SELECT * FROM hydration_table WHERE date = :date LIMIT 1")
    suspend fun getRecordByDate(date: String): HydrationRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: HydrationRecord)

    @Update
    suspend fun updateRecord(record: HydrationRecord)

    @Query("SELECT * FROM hydration_table ORDER BY date DESC LIMIT 7")
    suspend fun getLast7Records(): List<HydrationRecord>
}