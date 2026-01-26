package com.example.myplanner.ui.weekly

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myplanner.data.TaskEntity
import java.time.LocalDate




//Sedmicni pogled na aktivnosti svih dana u toku sedmice:



@Composable
fun WeeklyView(
    weekStartDate: LocalDate,
    tasksByDate: Map<LocalDate, List<TaskEntity>>,
    onDaySelected: (LocalDate) -> Unit,
    onBack: () -> Unit
)


{
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        // Header with Back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "< Back",
                modifier = Modifier.clickable { onBack() },
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Week of ${weekStartDate.dayOfMonth}/${weekStartDate.month.name} ${weekStartDate.year}",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.width(64.dp)) // to balance the row
        }

        Spacer(modifier = Modifier.height(16.dp))




        // Days in the week (7 days)
        val daysOfWeek = (0..6).map { weekStartDate.plusDays(it.toLong()) }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(daysOfWeek) { day ->
                val dayTasks: List<TaskEntity> = tasksByDate[day] ?: emptyList()
                Column(
                    modifier = Modifier
                        .width(60.dp)
                        .background(Color(0xFFE0E0E0))
                        .clickable { onDaySelected(day) }
                        .padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = day.dayOfMonth.toString())
                    // Small indicator if there are tasks
                    if (dayTasks.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color(0xFF4CAF50))
                        )
                    } else {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}
