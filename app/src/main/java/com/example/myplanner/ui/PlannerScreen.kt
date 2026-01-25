package com.example.myplanner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myplanner.data.*
import com.example.myplanner.viewmodel.TaskViewModel
import com.example.myplanner.viewmodel.TaskViewModelFactory
import java.time.LocalDate
import java.time.YearMonth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import com.example.myplanner.ui.components.TaskRow





@Composable
fun PlannerScreen(viewModel: TaskViewModel) {  //Removed the internal viewModel creation — now it only uses the viewModel passed as a parameter.
//i vise se ne koristi import androidx.lifecycle.viewmodel.compose.viewModel

//    //inicializacija pocetnog screena (ovdje je bila internal viewModel creation):
//    val context = LocalContext.current
//    val taskDao = TaskDatabase.getDatabase(context).taskDao()
//    val repository = TaskRepository(taskDao)
//
//    val viewModel: TaskViewModel = viewModel(
//        factory = TaskViewModelFactory(repository)
//    )





    // --- App State ---
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedMonthIndex by remember { mutableStateOf(selectedDate.monthValue - 1) }

    val tasks by viewModel.tasks.collectAsState(initial = emptyList()) //insures no runtime crash.






    // --- Filter tasks by type ---
    val todos = tasks.filter { it.type == TaskType.WORK }
    val goals = tasks.filter { it.type == TaskType.GENERAL }
    val exercises = tasks.filter { it.type == TaskType.HEALTH }




    // Dialog state
    var showDialog by remember { mutableStateOf(false) }
    var newTaskName by remember { mutableStateOf("") }
    var currentType by remember { mutableStateOf(TaskType.GENERAL) }





    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp)
    ) {





        // --- Month & Year Header ---
        Row(

            //inicijalizacija pocetnog screena kako ce i gdje sta da stoji za mjesec i godinu header:
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {

            IconButton(onClick = {
                selectedDate = selectedDate.minusMonths(1)
                selectedMonthIndex = selectedDate.monthValue - 1
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Month")
            }


            Text(
                text = "${selectedDate.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${selectedDate.year}",
                style = MaterialTheme.typography.titleMedium
            )

            IconButton(onClick = {
                selectedDate = selectedDate.plusMonths(1)
                selectedMonthIndex = selectedDate.monthValue - 1
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Month")
            }
        }





        // --- Optional: Full Month Strip ---
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            val months = listOf(
                "Jan","Feb","Mar","Apr","May","Jun",
                "Jul","Aug","Sep","Oct","Nov","Dec"
            )

            months.forEachIndexed { index, month ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .background(
                            color = if (selectedMonthIndex == index) Color(0xFF3F51B5) else Color.LightGray,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            selectedDate = selectedDate.withMonth(index + 1)
                            selectedMonthIndex = index
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = month,
                        color = if (selectedMonthIndex == index) Color.White else Color.Black
                    )
                }
            }
        }




        // --- Day Strip ---
        val daysInMonth = YearMonth.of(selectedDate.year, selectedDate.monthValue).lengthOfMonth()
        val dayList = (1..daysInMonth).toList()
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            dayList.forEach { day ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = if (selectedDate.dayOfMonth == day) Color(0xFF3F51B5) else Color.LightGray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedDate = selectedDate.withDayOfMonth(day) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day.toString(),
                        color = if (selectedDate.dayOfMonth == day) Color.White else Color.Black
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Task Sections ---
        SectionWithAddButton(
            title = "To-Dos",
            tasks = todos.filter { it.date == selectedDate },
            cardColor = Color(0xFFFFF9C4),
            onAddClick = {
                currentType = TaskType.WORK
                newTaskName = ""
                showDialog = true
            },
            onTaskChanged = viewModel::toggleTaskCompletion,
            onTaskDeleted = viewModel::deleteTask,
            onTaskEdited = {}
        )

        SectionWithAddButton(
            title = "Goals / Activities",
            tasks = goals.filter { it.date == selectedDate },
            cardColor = Color(0xFFC8E6C9),
            onAddClick = {
                currentType = TaskType.GENERAL
                newTaskName = ""
                showDialog = true
            },
            onTaskChanged = viewModel::toggleTaskCompletion,
            onTaskDeleted = viewModel::deleteTask,
            onTaskEdited = {}
        )

        SectionWithAddButton(
            title = "Exercises",
            tasks = exercises.filter { it.date == selectedDate },
            cardColor = Color(0xFFBBDEFB),
            onAddClick = {
                currentType = TaskType.HEALTH
                newTaskName = ""
                showDialog = true
            },
            onTaskChanged = viewModel::toggleTaskCompletion,
            onTaskDeleted = viewModel::deleteTask,
            onTaskEdited = {}
        )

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
                    TextButton(
                        onClick = {
                            if (newTaskName.isNotBlank()) {
                                viewModel.addTask(
                                    TaskEntity(
                                        name = newTaskName,
                                        date = selectedDate,// ✅ this ensures task is for the correct day
                                        type = currentType
                                    )
                                )
                                showDialog = false

                            }
                        }
                    ) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

// --- SectionWithAddButton ---
@Composable
fun SectionWithAddButton(
    title: String,
    tasks: List<TaskEntity>,
    cardColor: Color,
    onAddClick: () -> Unit,
    onTaskChanged: (TaskEntity) -> Unit,
    onTaskDeleted: (TaskEntity) -> Unit,
    onTaskEdited: (TaskEntity) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "+",
                    color = Color(0xFF3F51B5),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .clickable { onAddClick() }
                        .padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            tasks.forEach { task ->
                TaskRow(
                    task = task,
                    onTaskChanged = onTaskChanged,
                    onTaskDeleted = onTaskDeleted,
                    onTaskEdited = onTaskEdited,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}