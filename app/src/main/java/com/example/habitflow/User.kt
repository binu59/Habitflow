package com.example.habitflow

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "user_table")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val username: String,
    val email: String,
    val password: String // ⚠️ In real apps, store hashed passwords
)

