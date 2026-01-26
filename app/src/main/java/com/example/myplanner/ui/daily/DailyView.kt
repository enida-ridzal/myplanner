package com.example.myplanner.ui.daily

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myplanner.data.TaskEntity
import com.example.myplanner.data.TaskType
import com.example.myplanner.ui.components.Panel
import com.example.myplanner.ui.components.TaskRow
import java.time.LocalDate
import com.example.myplanner.viewmodel.TaskViewModel
import kotlinx.coroutines.flow.map



//Dnevni pregled - sta vidis kada kliknes na dan:
//DailyView should never store tasks in its own state. Always render tasks passed in as parameter.
// That way, whenever tasks changes in MyLifeOrganizerApp, Compose correctly re-renders only the tasks for that day.

@Composable
fun DailyView(

    //inicializacija dnevnog pogleda:
    date: LocalDate,
    taskViewModel: TaskViewModel,   // pass ViewModel instead of filtered tasks
    onBack: () -> Unit
) {

    // --- Dialog state ---
    var newTaskName by remember { mutableStateOf("") }
    var currentType by remember { mutableStateOf(TaskType.GENERAL) }
    var showDialog by remember { mutableStateOf(false) }



    // --- Collect tasks for this day live from ViewModel ---
    val tasksForDay by taskViewModel.tasks
        .map { tasks -> tasks.filter { it.date == date } } // Flow<List<TaskEntity>>
        .collectAsState(initial = emptyList()) // State<List<TaskEntity>>





    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        // Header
        Text(
            text = "Tasks for ${date.dayOfMonth} ${date.month.name.lowercase().replaceFirstChar { it.uppercase() }}",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        TextButton(onClick = onBack) {
            Text("← Back")
        }

        Spacer(modifier = Modifier.height(8.dp))







        // --- Tasks Panel ---
        Panel(title = "Tasks") {
            if (tasksForDay.isEmpty()) {
                Text(
                    text = "No tasks for this day",
                    color = Color.Gray,
                    modifier = Modifier.padding(8.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    tasksForDay.forEach { task ->
                        TaskRow(
                            task = task,
                            onTaskChanged = taskViewModel::toggleTaskCompletion,
                            onTaskDeleted = taskViewModel::deleteTask,
                            onTaskEdited = {},
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Add Task button
            TextButton(onClick = {
                currentType = TaskType.GENERAL
                newTaskName = ""
                showDialog = true
            }) {
                Text("+ Add Task")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Optional Panels (Goals, Lunch, Motivation) if you want
        Panel(title = "Goals") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(Color(0xFFD1C4E9)),
                contentAlignment = Alignment.Center
            ) { Text("Short Term Goal") }

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(Color(0xFFB39DDB)),
                contentAlignment = Alignment.Center
            ) { Text("Long Term Goal") }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Panel(title = "Lunch") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(Color(0xFFFFE0B2)),
                contentAlignment = Alignment.Center
            ) { Text("Lunch Suggestion") }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Panel(title = "Motivation") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(Color(0xFFBBDEFB)),
                contentAlignment = Alignment.Center
            ) { Text("Daily Motivation") }
        }
    }

    // --- Add Task Dialog ---
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add new ${currentType.name.lowercase().replaceFirstChar { it.uppercase() }}") },
            text = {
                TextField(
                    value = newTaskName,
                    onValueChange = { newTaskName = it },
                    placeholder = { Text("Enter task name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newTaskName.isNotBlank()) {
                        taskViewModel.addTask(
                            TaskEntity(name = newTaskName, date = date, type = currentType)
                        )
                        showDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}