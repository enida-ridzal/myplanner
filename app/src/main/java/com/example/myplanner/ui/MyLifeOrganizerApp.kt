package com.example.myplanner.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myplanner.data.*
import com.example.myplanner.data.TaskDatabase
import com.example.myplanner.data.TaskEntity
import com.example.myplanner.data.TaskRepository
import com.example.myplanner.ui.daily.DailyView
import com.example.myplanner.ui.PlannerScreen
import com.example.myplanner.ui.monthly.MonthlyView
import com.example.myplanner.ui.weekly.WeeklyView
import com.example.myplanner.ui.yearly.YearlyView
import com.example.myplanner.viewmodel.TaskViewModel
import com.example.myplanner.viewmodel.TaskViewModelFactory
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.map
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.flow.collectLatest



// --- Enum for ViewMode ---
enum class ViewMode {
    DAILY, WEEKLY, MONTHLY, YEARLY
}


@Composable
fun MyLifeOrganizerApp() {



    // --- Initialize Repository & ViewModel ---
    // ovo se pravo rijetko mjenja
    val context = LocalContext.current
    val dao = TaskDatabase.getDatabase(context).taskDao()
    val repository = remember { TaskRepository(dao) }

    val taskViewModel: TaskViewModel = viewModel(
        factory = TaskViewModelFactory(repository)
    )





    //// --- App state ---
    // ✅ MUST be var + by remember
    var selectedDate by remember { mutableStateOf(LocalDate.now())
    }
    var viewMode by remember { mutableStateOf(ViewMode.MONTHLY) //prvo stp vidimo je mjesecni pregled
    }





    // --- Observe tasks ---
    // --- Collect all tasks from ViewModel ---
    val tasksList: List<TaskEntity> by taskViewModel.tasks.collectAsState(initial = emptyList())

    // --- Group tasks by date for quick access ---
    val tasksByDate: Map<LocalDate, List<TaskEntity>> = remember(tasksList) {
        tasksList.groupBy { it.date }
    }




// --- Scaffold ---
//    In Python coding,
//    scaffolding refers to the technique of automatically generating the basic,
//    boilerplate code and directory structure for a new project or a component within a project.
//    It is used to provide a ready-made foundation, allowing developers to skip repetitive
//    setup tasks and jump straight into writing the core business logic.
//
    //By using scaffolding, developers can focus on unique problem-solving rather
    //than repetitive setup tasks, leading to more efficient and consistent software development
    //na nasem su ovo preveli kao "skela" vjerovatno nesto kao kostur


    Scaffold { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {

            when (viewMode) {
                ViewMode.DAILY -> DailyView(
                    date = selectedDate,
                    taskViewModel = taskViewModel,
                    onBack = { viewMode = ViewMode.MONTHLY } // Go back to month view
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

                ViewMode.MONTHLY -> PlannerScreen(
                    viewModel = taskViewModel,
                    onDaySelected = { date ->
                        selectedDate = date
                        viewMode = ViewMode.DAILY
                    }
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
                    onPreviousYear = { selectedDate = selectedDate.minusYears(1) },
                    onNextYear = { selectedDate = selectedDate.plusYears(1) },
                    onBack = { viewMode = ViewMode.MONTHLY }
                )
            }
        }
    }
}