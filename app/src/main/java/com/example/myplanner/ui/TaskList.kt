package com.example.myplanner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.DismissDirection
import androidx.compose.material.DismissValue
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.rememberDismissState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myplanner.data.TaskEntity
import com.example.myplanner.ui.components.TaskRow


@OptIn(ExperimentalMaterialApi::class)
@Composable
fun TaskList(
    tasks: List<TaskEntity>,
    onTaskChanged: (TaskEntity) -> Unit,
    onTaskDeleted: (TaskEntity) -> Unit,
    onTaskEdited: (TaskEntity) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(tasks, key = { it.id }) { task ->
            val dismissState = rememberDismissState()

            LaunchedEffect(dismissState.currentValue) {
                if (dismissState.isDismissed(DismissDirection.StartToEnd) ||
                    dismissState.isDismissed(DismissDirection.EndToStart)
                ) {
                    onTaskDeleted(task)
                }
            }

            SwipeToDismiss(
                state = dismissState,
                directions = setOf(DismissDirection.StartToEnd, DismissDirection.EndToStart),
                background = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Red)
                            .padding(16.dp)
                    )
                },
                dismissContent = {
                    TaskRow(
                        task = task,
                        onTaskChanged = onTaskChanged,
                        onTaskDeleted = onTaskDeleted,
                        onTaskEdited = onTaskEdited
                    )
                }
            )
        }
    }
}
