package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "templates")
data class TemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String,
    val thumbnail: String, // Hex color or reference name
    val templateJson: String, // Rich JSON layout configuration
    val createdAt: Long = System.currentTimeMillis()
)
