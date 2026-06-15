package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: Int = 1, // Only 1 active session at a time
    val userEmail: String,
    val loginTime: Long = System.currentTimeMillis()
)
