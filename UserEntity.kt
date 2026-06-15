package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String, // email is unique, suitable for primary key here
    val passwordHash: String, // Empty for Google auth-created users
    val fullName: String,
    val isGoogleUser: Boolean = false,
    val avatarUrl: String = "",
    val joinedAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long = System.currentTimeMillis()
)
