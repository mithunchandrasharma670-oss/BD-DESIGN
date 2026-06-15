package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "design_projects")
data class DesignProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val prompt: String,
    val title: String,
    val category: String,
    val stylePreset: String,
    val status: String = "Completed",
    val thumbnailColorHex: Long = 0xFF2563EB, // Color accent for beautiful dynamic rendering
    val generatedJson: String? = null, // Stores synthesized design templates
    val createdAt: Long = System.currentTimeMillis()
)
