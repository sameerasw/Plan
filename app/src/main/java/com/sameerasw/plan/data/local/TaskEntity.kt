package com.sameerasw.plan.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class TaskStatus { PLANNED, ONGOING, DONE }
enum class TaskPriority { WILL_DO, SHOULD_DO, MUST_DO }

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val details: String = "",
    val dateTime: Long? = null, // Epoch ms, null if unscheduled
    val status: TaskStatus = TaskStatus.PLANNED,
    val priority: TaskPriority = TaskPriority.SHOULD_DO,
    val listId: String, // Loose Foreign key to TaskListEntity
    
    // Future-proofing / Placeholders
    val locationJson: String? = null, // Serialized object for later map integration
    val subTasksJson: String? = null, // Serialized List<String> of subtask IDs
    val tagsJson: String? = null,     // Serialized List<String> of tag IDs

    // Sync metadata
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false // Soft delete for sync
)
