package com.example.myplanner.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myplanner.data.TaskDatabase
import com.example.myplanner.data.TaskEntity
import com.example.myplanner.data.TaskRepository
import com.example.myplanner.ui.daily.DailyView
import com.example.myplanner.ui.screens.PlannerScreen
import com.example.myplanner.ui.weekly.WeeklyView
import com.example.myplanner.ui.yearly.YearlyView
import com.example.myplanner.viewmodel.TaskViewModel
import com.example.myplanner.viewmodel.TaskViewModelFactory
import java.time.LocalDate
import java.time.YearMonth

enum class ViewMode {
    DAILY, WEEKLY, MONTHLY, YEARLY
}

@Composable
fun MyLifeOrganizerApp() {

    // --- ViewModel ---
    val context = LocalContext.current
    val dao = TaskDatabase.getDatabase(context).taskDao()
    val repository = remember { TaskRepository(dao) }

    val taskViewModel: TaskViewModel = viewModel(
        factory = TaskViewModelFactory(repository)
    )

    // ✅ MUST be var + by remember
    var selectedDate by remember {
        mutableStateOf(LocalDate.now())
    }

    var viewMode by remember {
        mutableStateOf(ViewMode.MONTHLY)
    }

    val tasks by taskViewModel.tasks.collectAsState()

    val tasksByDate = remember(tasks) {
        tasks.groupBy { it.date }
    }

    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            when (viewMode) {

                ViewMode.DAILY -> DailyView(
                    date = selectedDate,
                    tasks = tasksByDate[selectedDate] ?: emptyList(),
                    onTaskChanged = taskViewModel::toggleTaskCompletion,
                    onTaskDeleted = taskViewModel::deleteTask,
                    onTaskEdited = {},
                    onBack = { viewMode = ViewMode.MONTHLY }
                )

                ViewMode.WEEKLY -> WeeklyView(
                    weekStartDate = selectedDate,
                    tasksByDate = tasksByDate,
                    onDaySelected = {
                        selectedDate = it
                        viewMode = ViewMode.DAILY
                    },
                    onBack = { viewMode = ViewMode.MONTHLY }
                )

                ViewMode.MONTHLY -> PlannerScreen(
                    selectedDate = selectedDate,
                    tasks = tasks,
                    onDaySelected = {
                        selectedDate = it
                        viewMode = ViewMode.DAILY
                    },
                    onTaskChanged = taskViewModel::toggleTaskCompletion,
                    onTaskDeleted = taskViewModel::deleteTask,
                    onAddTask = { type, date, name ->
                        taskViewModel.addTask(
                            TaskEntity(
                                name = name,
                                date = date,
                                type = type
                            )
                        )
                    }
                )



                ViewMode.YEARLY -> YearlyView(
                    year = selectedDate.year,
                    tasksByDate = tasksByDate,
                    onDaySelected = { date ->
                        selectedDate = date
                        viewMode = ViewMode.DAILY
                    },
                    onMonthSelected = { month: YearMonth ->
                        selectedDate = month.atDay(1)
                        viewMode = ViewMode.MONTHLY
                    },
                    onPreviousYear = { selectedDate = selectedDate.minusYears(1) },
                    onNextYear = { selectedDate = selectedDate.plusYears(1) },
                    onBack = { viewMode = ViewMode.MONTHLY } // ✅ ADD THIS
                )
            }
        }
    }
}
