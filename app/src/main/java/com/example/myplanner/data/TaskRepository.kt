package com.example.myplanner.data

import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class TaskRepository(
    private val taskDao: TaskDao
) {

    /**
     * Single source of truth for tasks
     * Exposed as StateFlow<List<TaskEntity>>
     */
    val allTasks: StateFlow<List<TaskEntity>> =
        taskDao.getAllTasks()
            .stateIn(
                scope = CoroutineScope(Dispatchers.IO),
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    suspend fun insert(task: TaskEntity) {
        taskDao.insert(task)
    }

    suspend fun update(task: TaskEntity) {
        taskDao.update(task)
    }

    suspend fun delete(task: TaskEntity) {
        taskDao.delete(task)
    }
}
