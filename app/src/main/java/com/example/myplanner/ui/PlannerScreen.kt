package com.example.myplanner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myplanner.viewmodel.TaskViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward

@Composable
fun PlannerScreen(
    viewModel: TaskViewModel,
    onDaySelected: (LocalDate) -> Unit
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedMonthIndex by remember { mutableStateOf(selectedDate.monthValue - 1) }

    val tasks by viewModel.tasks.collectAsState()

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(bottom = 16.dp)) {

        // --- Month & Year Header ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            IconButton(onClick = {
                selectedDate = selectedDate.minusMonths(1)
                selectedMonthIndex = selectedDate.monthValue - 1
            }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Month") }

            Text(
                text = "${selectedDate.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${selectedDate.year}",
                style = MaterialTheme.typography.titleMedium
            )

            IconButton(onClick = {
                selectedDate = selectedDate.plusMonths(1)
                selectedMonthIndex = selectedDate.monthValue - 1
            }) { Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Month") }
        }

        // --- Month strip ---
        val months = listOf(
            "Jan","Feb","Mar","Apr","May","Jun",
            "Jul","Aug","Sep","Oct","Nov","Dec"
        )
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            months.forEachIndexed { index, month ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .background(
                            color = if (selectedMonthIndex == index) Color(0xFF3F51B5) else Color.LightGray,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            selectedDate = selectedDate.withMonth(index + 1)
                            selectedMonthIndex = index
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = month,
                        color = if (selectedMonthIndex == index) Color.White else Color.Black
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- Day Names Row ---
        val dayNames = listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dayNames.forEach { dayName ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) { Text(dayName, style = MaterialTheme.typography.bodySmall) }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // --- Day Buttons ---
        val yearMonth = YearMonth.of(selectedDate.year, selectedDate.monthValue)
        val firstDayOfMonth = yearMonth.atDay(1)

        // Monday = 0, Sunday = 6
        val startDayIndex = (firstDayOfMonth.dayOfWeek.value + 6) % 7
        val daysInMonth = yearMonth.lengthOfMonth()

        val dayCells = mutableListOf<LocalDate?>()
        repeat(startDayIndex) { dayCells.add(null) } // leading empty cells
        for (day in 1..daysInMonth) dayCells.add(yearMonth.atDay(day))

        // pad last week to always have 7 days
        while (dayCells.size % 7 != 0) dayCells.add(null)

        val rows = dayCells.chunked(7)
        rows.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                week.forEach { dayDate ->
                    if (dayDate != null) {
                        val isToday = dayDate == LocalDate.now()
                        val isWeekend = dayDate.dayOfWeek == DayOfWeek.SATURDAY ||
                                dayDate.dayOfWeek == DayOfWeek.SUNDAY

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(
                                    color = when {
                                        isToday -> Color(0xFFD1C4E9) // light purple
                                        isWeekend -> Color.LightGray //weeknd a little darker grey
                                        else -> Color(0xFFE0E0E0) // light gray for working days
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { onDaySelected(dayDate) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayDate.dayOfMonth.toString(),
                                color = Color.Black
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                        ) // invisible placeholder
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
