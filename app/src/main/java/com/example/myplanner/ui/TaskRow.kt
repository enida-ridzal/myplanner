package com.example.myplanner.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.myplanner.data.TaskEntity

@Composable
fun TaskRow(
    task: TaskEntity,
    onTaskChanged: (TaskEntity) -> Unit,
    onTaskDeleted: (TaskEntity) -> Unit,
    onTaskEdited: (TaskEntity) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var editedText by remember { mutableStateOf(task.name) }

    // --- Edit Dialog ---
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Edit Task") },
            text = {
                TextField(
                    value = editedText,
                    onValueChange = { editedText = it },
                    placeholder = { Text("Task name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editedText.isNotBlank()) {
                        onTaskEdited(task.copy(name = editedText))
                        showDialog = false
                    }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- Task Row UI ---
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { showDialog = true },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = task.name,
                modifier = Modifier.weight(1f),
                textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                style = MaterialTheme.typography.bodyLarge
            )

            Row {
                Checkbox(
                    checked = task.isDone,
                    onCheckedChange = { checked ->
                        onTaskChanged(task.copy(isDone = checked))
                    }
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(onClick = { onTaskDeleted(task) }) {
                    Text("Delete")
                }
            }
        }
    }
}
