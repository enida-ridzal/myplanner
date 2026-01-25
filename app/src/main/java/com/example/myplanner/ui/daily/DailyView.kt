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
import com.example.myplanner.ui.components.Panel
import com.example.myplanner.ui.components.TaskRow
import java.time.LocalDate



@Composable
fun DailyView(
    date: LocalDate,
    tasks: List<TaskEntity>,
    onTaskChanged: (TaskEntity) -> Unit,
    onTaskDeleted: (TaskEntity) -> Unit,
    onTaskEdited: (TaskEntity) -> Unit, // Added this parameter
    onBack: () -> Unit
) {
    val currentDate = date

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        // Header
        Text(
            text = "Tasks for ${currentDate.dayOfMonth} " +
                    currentDate.month.name.lowercase()
                        .replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        TextButton(onClick = onBack) {
            Text("← Back")
        }

        // Tasks Panel
        Panel(title = "Tasks") {
            if (tasks.isEmpty()) {
                Text(
                    text = "No tasks for this day",
                    color = Color.Gray,
                    modifier = Modifier.padding(8.dp)
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tasks.forEach { task ->
                        TaskRow(
                            task = task,
                            onTaskChanged = onTaskChanged,
                            onTaskDeleted = onTaskDeleted,
                            onTaskEdited = onTaskEdited,  // Added this
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Optional panels
        Panel(title = "Goals") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(Color(0xFFD1C4E9)),
                contentAlignment = Alignment.Center
            ) {
                Text("Short Term Goal")
            }

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(Color(0xFFB39DDB)),
                contentAlignment = Alignment.Center
            ) {
                Text("Long Term Goal")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Panel(title = "Lunch") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(Color(0xFFFFE0B2)),
                contentAlignment = Alignment.Center
            ) {
                Text("Lunch Suggestion")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Panel(title = "Motivation") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(Color(0xFFBBDEFB)),
                contentAlignment = Alignment.Center
            ) {
                Text("Daily Motivation")
            }
        }
    }
}


