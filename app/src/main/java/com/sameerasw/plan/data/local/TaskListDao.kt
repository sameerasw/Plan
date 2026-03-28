package com.sameerasw.plan.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskListDao {
    @Query("SELECT * FROM lists WHERE isDeleted = 0 ORDER BY createdAt ASC")
    fun getAllLists(): Flow<List<TaskListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertList(taskList: TaskListEntity): Long

    @Update
    fun updateList(taskList: TaskListEntity): Int

    // Soft delete
    @Query("UPDATE lists SET isDeleted = 1, updatedAt = :timestamp WHERE id = :listId")
    fun markListAsDeleted(listId: String, timestamp: Long = System.currentTimeMillis()): Int
    
    @Delete
    fun hardDeleteList(taskList: TaskListEntity): Int
}
