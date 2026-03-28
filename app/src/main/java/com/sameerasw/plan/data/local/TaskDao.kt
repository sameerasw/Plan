package com.sameerasw.plan.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE isDeleted = 0 ORDER BY priority DESC, dateTime ASC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE listId = :listId AND isDeleted = 0 ORDER BY priority DESC, dateTime ASC")
    fun getTasksForList(listId: String): Flow<List<TaskEntity>>
    
    @Query("SELECT * FROM tasks WHERE dateTime IS NOT NULL AND isDeleted = 0 ORDER BY dateTime ASC")
    fun getScheduledTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTask(task: TaskEntity): Long

    @Update
    fun updateTask(task: TaskEntity): Int

    // Soft delete
    @Query("UPDATE tasks SET isDeleted = 1, updatedAt = :timestamp WHERE id = :taskId")
    fun markTaskAsDeleted(taskId: String, timestamp: Long = System.currentTimeMillis()): Int
    
    // Hard delete for cleanup/sync resolution if needed
    @Delete
    fun hardDeleteTask(task: TaskEntity): Int
}
