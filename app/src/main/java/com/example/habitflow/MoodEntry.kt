package com.example.habitflow

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_table")
data class MoodEntry(

    val mood: String,
    val notes: String,
    val dateTime: String,

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0
)
