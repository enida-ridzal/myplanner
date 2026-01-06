package com.example.myplanner.ui.monthly

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myplanner.data.TaskEntity
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun MonthlyView(
    month: YearMonth,
    tasksByDate: Map<LocalDate, List<TaskEntity>>,
    onDaySelected: (LocalDate) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // --- Header ---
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
                text = "${month.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${month.year}",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.width(64.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Calendar days ---
        val daysInMonth = month.lengthOfMonth()
        val firstDay = month.atDay(1)
        val startDayOfWeek = firstDay.dayOfWeek.value % 7 // Sunday = 0

        // Build list of all day cells including empty cells at start
        val dayCells = mutableListOf<LocalDate?>()
        repeat(startDayOfWeek) { dayCells.add(null) } // empty cells
        for (day in 1..daysInMonth) {
            dayCells.add(month.atDay(day))
        }

        // Display in rows of 7 days
        val rows = dayCells.chunked(7)
        rows.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                week.forEach { date ->
                    if (date != null) {
                        val hasTasks = tasksByDate[date]?.isNotEmpty() == true
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(if (hasTasks) Color(0xFF4CAF50) else Color(0xFFBDBDBD))
                                .clickable { onDaySelected(date) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = date.dayOfMonth.toString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                        }
                    } else {
                        // empty cell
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
}
