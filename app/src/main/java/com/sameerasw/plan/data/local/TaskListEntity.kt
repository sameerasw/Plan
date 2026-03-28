package com.sameerasw.plan.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "lists")
data class TaskListEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val iconResName: String, // String representation of the drawable resource
    val colorHex: String, // Dynamic color hex for list branding, e.g., "#FF0000"
    
    // Sync metadata
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)
