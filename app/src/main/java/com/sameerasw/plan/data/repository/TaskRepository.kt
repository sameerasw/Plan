package com.sameerasw.plan.data.repository

import com.sameerasw.plan.data.local.TaskDao
import com.sameerasw.plan.data.local.TaskEntity
import com.sameerasw.plan.data.local.TaskListDao
import com.sameerasw.plan.data.local.TaskListEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class TaskRepository(
    private val taskDao: TaskDao,
    private val taskListDao: TaskListDao
) {

    // --- Task List Operations ---
    val allLists: Flow<List<TaskListEntity>> = taskListDao.getAllLists()

    suspend fun createList(list: TaskListEntity) = withContext(Dispatchers.IO) {
        taskListDao.insertList(list)
    }

    suspend fun updateList(list: TaskListEntity) = withContext(Dispatchers.IO) {
        taskListDao.updateList(list.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteListSoft(listId: String) = withContext(Dispatchers.IO) {
        taskListDao.markListAsDeleted(listId)
    }

    // --- Task Operations ---
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()
    val scheduledTasks: Flow<List<TaskEntity>> = taskDao.getScheduledTasks()

    fun getTasksForList(listId: String): Flow<List<TaskEntity>> {
        return taskDao.getTasksForList(listId)
    }

    suspend fun createTask(task: TaskEntity) = withContext(Dispatchers.IO) {
        taskDao.insertTask(task)
    }

    suspend fun updateTask(task: TaskEntity) = withContext(Dispatchers.IO) {
        taskDao.updateTask(task.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteTaskSoft(taskId: String) = withContext(Dispatchers.IO) {
        taskDao.markTaskAsDeleted(taskId)
    }
}
