package com.example.myplanner.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val dao: TaskDao) {

    fun getAllTasksFlow(): Flow<List<TaskEntity>> {
        return dao.getAllTasks() // ✅ Now this works
    }

    suspend fun insertTask(task: TaskEntity) = dao.insertTask(task)

    suspend fun deleteTask(task: TaskEntity) = dao.deleteTask(task)

    suspend fun toggleCompletion(task: TaskEntity) {
        dao.updateTask(task.copy(completed = !task.completed))
    }
}
