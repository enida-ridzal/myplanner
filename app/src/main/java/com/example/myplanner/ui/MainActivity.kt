package com.example.myplanner.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.example.myplanner.data.TaskDatabase
import com.example.myplanner.data.TaskRepository
import com.example.myplanner.ui.MyLifeOrganizerApp
import com.example.myplanner.ui.theme.MyPlannerTheme
import com.example.myplanner.viewmodel.TaskViewModel
import com.example.myplanner.viewmodel.TaskViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1️⃣ Initialize Room database
        val database = TaskDatabase.getDatabase(this)

        // 2️⃣ Initialize repository
        val repository = TaskRepository(database.taskDao())

        // 3️⃣ Create ViewModelFactory with repository
        val taskViewModelFactory = TaskViewModelFactory(repository)

        // 4️⃣ Obtain TaskViewModel from factory
        val taskViewModel = ViewModelProvider(this, taskViewModelFactory)
            .get(TaskViewModel::class.java)

        // 5️⃣ Launch Compose app
        setContent {
            MyPlannerTheme {
                MyLifeOrganizerApp(taskViewModel)
            }
        }
    }
}
