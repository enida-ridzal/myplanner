package com.example.myplanner.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.myplanner.data.TaskEntity
import com.example.myplanner.data.TaskType

@Composable
fun TaskRow(
    task: TaskEntity,
    onTaskChanged: (TaskEntity) -> Unit,
    onTaskDeleted: (TaskEntity) -> Unit,
    onTaskEdited: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    // Local state for checkbox so UI updates immediately
    var isChecked by remember { mutableStateOf(task.completed) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isChecked,
            onCheckedChange = { checked ->
                isChecked = checked
                onTaskChanged(task.copy(completed = checked))
            },
            colors = CheckboxDefaults.colors(
                checkedColor = task.type.color()
            )
        )

        Text(
            text = task.name,
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp)
        )

        IconButton(onClick = { onTaskEdited(task) }) {
            Icon(Icons.Default.Edit, contentDescription = "Edit")
        }

        IconButton(onClick = { onTaskDeleted(task) }) {
            Icon(Icons.Default.Delete, contentDescription = "Delete")
        }
    }
}

// Helper to get color based on TaskType
fun TaskType.color(): Color = when(this) {
    TaskType.GENERAL -> Color(0xFF607D8B)
    TaskType.WORK -> Color(0xFF3F51B5)
    TaskType.PERSONAL -> Color(0xFF009688)
    TaskType.HEALTH -> Color(0xFFE91E63)
    TaskType.STUDY -> Color(0xFF795548)
}
