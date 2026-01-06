package com.example.myplanner.ui.yearly

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth


// Replace Task with your actual Task model
data class Task(val date: LocalDate)

@Composable
fun MiniMonthCalendar(
    yearMonth: YearMonth,
    onDaySelected: (LocalDate) -> Unit,
    tasksByDate: Map<LocalDate, List<Task>> // <- Task from ViewModel
) {
    val today = LocalDate.now()
    val firstDayOfMonth = yearMonth.atDay(1)
    val daysInMonth = yearMonth.lengthOfMonth()

    // Monday = 1 ... Sunday = 7
    val startOffset = firstDayOfMonth.dayOfWeek.value - DayOfWeek.MONDAY.value

    Column {
        var dayCounter = 1

        for (week in 0..5) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (dayOfWeek in 0..6) {
                    val cellIndex = week * 7 + dayOfWeek

                    if (cellIndex < startOffset || dayCounter > daysInMonth) {
                        Spacer(modifier = Modifier.size(28.dp))
                    } else {
                        val date = yearMonth.atDay(dayCounter)
                        val isToday = date == today
                        val tasks = tasksByDate[date] ?: emptyList()

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .clickable { onDaySelected(date) }
                        ) {
                            // Day number with today highlight
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isToday)
                                            MaterialTheme.colorScheme.primary
                                        else
                                            MaterialTheme.colorScheme.surface
                                    )
                            ) {
                                Text(
                                    text = dayCounter.toString(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isToday)
                                        MaterialTheme.colorScheme.onPrimary
                                    else
                                        MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            // Task dots (up to 3)
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                tasks.take(3).forEach { _ ->
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .padding(1.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                            }
                        }

                        dayCounter++
                    }
                }
            }
        }
    }
}
