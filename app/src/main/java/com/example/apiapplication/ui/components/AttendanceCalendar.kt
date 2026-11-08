package com.example.apiapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.apiapplication.data.util.JalaliCalendar

enum class AttendanceMarker { PRESENT, ABSENT }

private val WEEKDAY_LABELS = listOf("Sa", "Su", "Mo", "Tu", "We", "Th", "Fr")

@Composable
fun MonthCalendar(
    title: String,
    year: Int,
    month: Int,
    dayMarkers: Map<Int, AttendanceMarker>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                WEEKDAY_LABELS.forEach { label ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            val leadingBlanks = JalaliCalendar.dayOfWeek(year, month, 1)
            val daysInMonth = JalaliCalendar.daysInMonth(year, month)
            val cells: List<Int?> = List(leadingBlanks) { null } + (1..daysInMonth).toList()

            cells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (day != null) {
                                DayCell(
                                    day = day,
                                    marker = dayMarkers[day],
                                    modifier = Modifier
                                )
                            } else {
                                Spacer(Modifier.height(28.dp))
                            }
                        }
                    }
                    repeat(7 - week.size) {
                        Box(Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            CalendarLegend()
        }
    }
}

@Composable
private fun DayCell(
    day: Int,
    marker: AttendanceMarker?,
    modifier: Modifier = Modifier
) {
    val containerColor = when (marker) {
        AttendanceMarker.PRESENT -> MaterialTheme.colorScheme.primary
        AttendanceMarker.ABSENT -> MaterialTheme.colorScheme.errorContainer
        null -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val textColor = when (marker) {
        AttendanceMarker.PRESENT -> MaterialTheme.colorScheme.onPrimary
        AttendanceMarker.ABSENT -> MaterialTheme.colorScheme.onErrorContainer
        null -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val shape = if (marker == null) MaterialTheme.shapes.extraSmall else CircleShape
    val borderWidth = if (marker == AttendanceMarker.ABSENT) 1.dp else 0.dp
    val borderMinimum = if (marker == AttendanceMarker.ABSENT) {
        MaterialTheme.colorScheme.error
    } else {
        Color.Transparent
    }

    Box(
        modifier = modifier
            .size(28.dp)
            .clip(shape)
            .then(
                if (borderWidth > 0.dp) {
                    Modifier.border(width = borderWidth, color = borderMinimum, shape = shape)
                } else {
                    Modifier
                }
            )
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.toString(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = textColor
        )
    }
}

@Composable
private fun CalendarLegend(modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        LegendDot(color = MaterialTheme.colorScheme.primary, label = "Present")
        LegendDot(color = MaterialTheme.colorScheme.errorContainer, label = "Absent")
    }
}

@Composable
private fun LegendDot(
    color: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.size(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
