package com.example.habitflow

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.*

@Entity(tableName = "hydration_table")

data class HydrationRecord(
    @PrimaryKey val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    var waterCount: Int = 0,
    var intervalMinutes: Int = 30,
    var isReminderActive: Boolean = false
)
