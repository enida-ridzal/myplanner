package com.example.myplanner.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myplanner.data.TaskEntity
import com.example.myplanner.data.TaskRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

class TaskViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    /**
     * StateFlow of all tasks from repository
     * This is the single source of truth for UI
     */
    val allTasks: StateFlow<List<TaskEntity>> =
        repository.allTasks

    /**
     * Insert or update a task
     */
    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.update(task)
        }
    }

    /**
     * Delete a task
     */
    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.delete(task)
        }
    }

    /**
     * Optional: Insert new task
     */
    fun addTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.insert(task)
        }
    }
}
