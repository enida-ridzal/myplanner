package com.example.myplanner.ui.addtask

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myplanner.data.TaskEntity
import java.time.LocalDate

@Composable
fun AddTaskView(
    onAddTask: (TaskEntity) -> Unit,  // Callback when task is added
    onClose: () -> Unit               // Callback to close the add task view
) {
    // Internal date state
    var currentDate by remember { mutableStateOf(LocalDate.now()) }

    // Task name input
    var taskName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Add Task for ${currentDate.dayOfMonth}-${currentDate.month}-${currentDate.year}",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = taskName,
            onValueChange = { taskName = it },
            label = { Text("Task Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    if (taskName.isNotBlank()) {
                        val newTask = TaskEntity(
                            name = taskName,
                            date = currentDate
                        )
                        onAddTask(newTask)
                        taskName = "" // Clear input
                    }
                }
            ) {
                Text("Add Task")
            }

            OutlinedButton(onClick = onClose) {
                Text("Cancel")
            }
        }
    }
}
