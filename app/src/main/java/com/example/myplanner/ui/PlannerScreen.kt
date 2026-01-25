package com.example.myplanner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myplanner.data.TaskEntity
import com.example.myplanner.data.TaskType
import com.example.myplanner.ui.components.TaskRow
import java.time.LocalDate

@Composable
fun PlannerScreen(
    selectedDate: LocalDate,
    tasks: List<TaskEntity>,
    onDaySelected: (LocalDate) -> Unit,
    onTaskChanged: (TaskEntity) -> Unit,
    onTaskDeleted: (TaskEntity) -> Unit,
    onAddTask: (TaskType, LocalDate, String) -> Unit
) {
    val daysInMonth = (1..selectedDate.lengthOfMonth()).toList()

    val tasksForDay = tasks.filter { it.date == selectedDate }

    val todos = tasksForDay.filter { it.type == TaskType.WORK }
    val goals = tasksForDay.filter { it.type == TaskType.GENERAL }
    val exercises = tasksForDay.filter { it.type == TaskType.HEALTH }

    var showDialog by remember { mutableStateOf(false) }
    var taskName by remember { mutableStateOf("") }
    var currentType by remember { mutableStateOf(TaskType.WORK) }

    Column(modifier = Modifier.fillMaxSize()) {

        // --- Month strip ---
        LazyRow(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(daysInMonth) { index, day ->
                val date = selectedDate.withDayOfMonth(day)

                Box(
                    modifier = Modifier
                        .background(
                            if (date == selectedDate) Color(0xFF3F51B5) else Color.LightGray,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onDaySelected(date) }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day.toString(),
                        color = if (date == selectedDate) Color.White else Color.Black
                    )
                }
            }
        }

        Section("To-Dos", todos, Color(0xFFFFF9C4), {
            currentType = TaskType.WORK
            showDialog = true
        }, onTaskChanged, onTaskDeleted)

        Section("Goals", goals, Color(0xFFC8E6C9), {
            currentType = TaskType.GENERAL
            showDialog = true
        }, onTaskChanged, onTaskDeleted)

        Section("Exercises", exercises, Color(0xFFBBDEFB), {
            currentType = TaskType.HEALTH
            showDialog = true
        }, onTaskChanged, onTaskDeleted)
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    onAddTask(currentType, selectedDate, taskName)
                    taskName = ""
                    showDialog = false
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            },
            title = { Text("Add task") },
            text = {
                TextField(
                    value = taskName,
                    onValueChange = { taskName = it },
                    placeholder = { Text("Task name") }
                )
            }
        )
    }
}

@Composable
private fun Section(
    title: String,
    tasks: List<TaskEntity>,
    color: Color,
    onAdd: () -> Unit,
    onTaskChanged: (TaskEntity) -> Unit,
    onTaskDeleted: (TaskEntity) -> Unit
) {
    Card(
        modifier = Modifier.padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, modifier = Modifier.weight(1f))
                Text("+", modifier = Modifier.clickable { onAdd() })
            }
            tasks.forEach {
                TaskRow(it, onTaskChanged, onTaskDeleted, onTaskEdited = { /* TODO: implement later */ })
            }
        }
    }
}
