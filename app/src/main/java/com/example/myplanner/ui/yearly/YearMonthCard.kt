package com.example.myplanner.ui.yearly

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import androidx.compose.foundation.clickable


@Composable
fun YearMonthCard(
    yearMonth: YearMonth,
    onDaySelected: (LocalDate) -> Unit,
    onMonthSelected: (YearMonth) -> Unit,
    tasksByDate: Map<LocalDate, List<Task>> // <- Task from ViewModel
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {

            // Month title clickable
            Text(
                text = yearMonth.month.getDisplayName(
                    TextStyle.FULL,
                    Locale.getDefault()
                ),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onMonthSelected(yearMonth) }
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Mini calendar with task dots
            MiniMonthCalendar(
                yearMonth = yearMonth,
                onDaySelected = onDaySelected,
                tasksByDate = tasksByDate
            )
        }
    }
}
