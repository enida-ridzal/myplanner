package com.example.myplanner.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val date: LocalDate,// ✅ LocalDate, not String
    val type: TaskType = TaskType.GENERAL,
    val completed: Boolean = false
)
