

package com.example.myplanner.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myplanner.data.TaskEntity
import com.example.myplanner.ui.daily.DailyView
import com.example.myplanner.ui.monthly.MonthlyView
import com.example.myplanner.ui.weekly.WeeklyView
import com.example.myplanner.ui.yearly.YearlyView
import com.example.myplanner.viewmodel.TaskViewModel
import java.time.LocalDate
import java.time.YearMonth






enum class ViewMode {
    DAILY, WEEKLY, MONTHLY, YEARLY
}





@Composable
fun MyLifeOrganizerApp(




taskViewModel: TaskViewModel
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var viewMode by remember { mutableStateOf(ViewMode.MONTHLY) }

    // Collect tasks from ViewModel (Room entities!)
    val allTasks by taskViewModel.allTasks.collectAsState(initial = emptyList())

    // Group by date
    //val tasksByDate: Map<LocalDate, List<TaskEntity>> =    allTasks.groupBy { it.date }
    val tasksByDate = allTasks.groupBy { it.date }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            when (viewMode) {

                ViewMode.DAILY -> DailyView(
                    date = selectedDate,
                    tasks = tasksByDate[selectedDate] ?: emptyList<TaskEntity>(),
                    onTaskChanged = { taskViewModel.updateTask(it) },
                    onTaskDeleted = { taskViewModel.deleteTask(it) },
                    onBack = { viewMode = ViewMode.MONTHLY }
                )

                ViewMode.WEEKLY -> WeeklyView(
                    weekStartDate = selectedDate,
                    tasksByDate = tasksByDate,
                    onDaySelected = { date ->
                        selectedDate = date
                        viewMode = ViewMode.DAILY
                    },
                    onBack = { viewMode = ViewMode.MONTHLY }
                )

                ViewMode.MONTHLY -> MonthlyView(
                    month = YearMonth.from(selectedDate),
                    tasksByDate = tasksByDate,
                    onDaySelected = { date ->
                        selectedDate = date
                        viewMode = ViewMode.DAILY
                    },
                    onBack = { viewMode = ViewMode.YEARLY }
                )

                ViewMode.YEARLY -> YearlyView(
                    year = selectedDate.year,
                    tasksByDate = tasksByDate,
                    onDaySelected = { date ->
                        selectedDate = date
                        viewMode = ViewMode.DAILY
                    },
                    onMonthSelected = { month ->
                        selectedDate = month.atDay(1)
                        viewMode = ViewMode.MONTHLY
                    },
                    onPreviousYear = {
                        selectedDate = selectedDate.minusYears(1)
                    },
                    onNextYear = {
                        selectedDate = selectedDate.plusYears(1)
                    }
                )
            }
        }
    }
}
