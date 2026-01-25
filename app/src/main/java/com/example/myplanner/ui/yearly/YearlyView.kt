package com.example.myplanner.ui.yearly

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myplanner.data.TaskEntity
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth

@Composable
fun YearlyView(
    year: Int,
    tasksByDate: Map<LocalDate, List<TaskEntity>>,
    onDaySelected: (LocalDate) -> Unit,
    onMonthSelected: (YearMonth) -> Unit,
    onPreviousYear: () -> Unit,
    onNextYear: () -> Unit,
    onBack: () -> Unit // ✅ must be here
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // --- Year header with navigation ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "<",
                modifier = Modifier
                    .clickable { onPreviousYear() }
                    .padding(8.dp),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = year.toString(),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = ">",
                modifier = Modifier
                    .clickable { onNextYear() }
                    .padding(8.dp),
                style = MaterialTheme.typography.titleLarge
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- List of months ---
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(Month.values()) { month ->
                val monthStart = LocalDate.of(year, month, 1)
                val daysInMonth = monthStart.lengthOfMonth()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFE0E0E0))
                        .padding(8.dp)
                        .clickable { onMonthSelected(YearMonth.of(year, month)) }
                ) {
                    // Month header
                    Text(
                        text = month.name.lowercase()
                            .replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Row of days in month
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (day in 1..daysInMonth) {
                            val date = LocalDate.of(year, month, day)
                            val hasTasks = tasksByDate[date]?.isNotEmpty() == true

                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(if (hasTasks) Color(0xFF4CAF50) else Color(0xFFBDBDBD))
                                    .clickable { onDaySelected(date) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.toString(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
