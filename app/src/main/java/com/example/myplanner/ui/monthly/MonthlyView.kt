package com.example.myplanner.ui.monthly

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myplanner.data.TaskEntity
import java.time.LocalDate
import java.time.YearMonth
import java.time.DayOfWeek



//Mjesecni pogled na aktivnosti svih dana u toku mjeseca:


@Composable
fun MonthlyView(
    month: YearMonth,
    tasksByDate: Map<LocalDate, List<TaskEntity>>,
    selectedDate: LocalDate,
    onDaySelected: (LocalDate) -> Unit,
    onBack: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val today = LocalDate.now()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
    }


    // --- Header with Back and month navigation ---
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("< Back", modifier = Modifier.clickable { onBack() }, style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPreviousMonth) { Text("<") }
            Text(
                text = "${month.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${month.year}",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            IconButton(onClick = onNextMonth) { Text(">") }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // --- Day names row (Monday first) ---
    val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        dayNames.forEach { dayName ->
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(text = dayName, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // --- Build all day cells ---
    val daysInMonth = month.lengthOfMonth()
    val firstDayOfMonth = month.atDay(1)
    val firstDayIndex = (firstDayOfMonth.dayOfWeek.value + 6) % 7 // Monday=0, Sunday=6

    val dayCells = mutableListOf<LocalDate?>()
    repeat(firstDayIndex) { dayCells.add(null) } // empty cells
    for (day in 1..daysInMonth) {
        dayCells.add(month.atDay(day))
    }

    // --- Display in rows of 7 days ---
    val rows = dayCells.chunked(7)
    rows.forEach { week ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            week.forEach { date ->
                if (date != null) {
                    val isToday = date == LocalDate.now()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(
                                color = when {
                                    isToday -> Color(0xFFD1C4E9) // light purple for today
                                    else -> Color(0xFFE0E0E0)
                                },
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onDaySelected(date) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = date.dayOfMonth.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Black
                        )
                    }
                } else {
                    // Empty placeholder cell
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}
