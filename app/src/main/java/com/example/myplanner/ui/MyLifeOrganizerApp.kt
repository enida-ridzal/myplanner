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
import com.example.myplanner.ui.screens.PlannerScreen
import com.example.myplanner.ui.weekly.WeeklyView
import com.example.myplanner.ui.yearly.YearlyView
import com.example.myplanner.viewmodel.TaskViewModel
import com.example.myplanner.viewmodel.TaskViewModelFactory
import java.time.LocalDate
import java.time.YearMonth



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
    var viewMode by remember { mutableStateOf(ViewMode.MONTHLY)
    }





    // --- Observe tasks ---
    val tasks by taskViewModel.tasks.collectAsState(initial = emptyList())





    // --- Group tasks by LocalDate ---
    val tasksByDate = remember(tasks) {
        tasks.groupBy { it.date }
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

    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            when (viewMode) {


                // --- Daily View ---
                ViewMode.DAILY -> DailyView(
                    date = selectedDate, // ✅ parameter name must match DailyView.kt
                    tasks = tasksByDate[selectedDate] ?: emptyList(),
                    onTaskChanged = taskViewModel::toggleTaskCompletion,
                    onTaskDeleted = taskViewModel::deleteTask,
                    onTaskEdited = { /* implement edit logic */ },  //2do
                    onBack = { viewMode = ViewMode.MONTHLY }// ✅ matches DailyView parameter
                )


                // --- Weekly View / PlannerScreen ---
                ViewMode.WEEKLY -> WeeklyView(
                    weekStartDate = selectedDate,// ✅ parameter must match WeeklyView.kt
                    tasksByDate = tasksByDate,
                    onDaySelected = { date ->// ✅ must match the parameter name in WeeklyView.kt
                        selectedDate = date
                        viewMode = ViewMode.DAILY
                    },
                    onBack = { viewMode = ViewMode.MONTHLY }
                )




                // --- Monthly / PlannerScreen ---
                ViewMode.MONTHLY -> PlannerScreen(viewModel = taskViewModel) // ✅ pass ViewModel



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
