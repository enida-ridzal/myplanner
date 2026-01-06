package com.example.myplanner.ui.components


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myplanner.data.TaskEntity

@Composable
fun TaskRow(
    task: TaskEntity,
    onTaskChanged: (TaskEntity) -> Unit,
    onTaskDeleted: (TaskEntity) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF5F5F5))
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = task.isDone,
            onCheckedChange = { onTaskChanged(task.copy(isDone = it)) }
        )
        Text(task.name)
        IconButton(onClick = { onTaskDeleted(task) }) {
            Icon(Icons.Default.Delete, contentDescription = "Delete")
        }
    }
}
