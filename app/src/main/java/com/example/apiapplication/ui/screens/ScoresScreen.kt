package com.example.apiapplication.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apiapplication.data.db.ScoreEntity
import com.example.apiapplication.data.model.Attendance
import com.example.apiapplication.data.model.Homework
import com.example.apiapplication.data.model.Semester
import com.example.apiapplication.data.repository.AppRepository
import com.example.apiapplication.ui.components.AttendanceMarker
import com.example.apiapplication.ui.components.EmptyState
import com.example.apiapplication.ui.components.ExpandIcon
import com.example.apiapplication.ui.components.GradeBadge
import com.example.apiapplication.ui.components.HeroHeader
import com.example.apiapplication.ui.components.LoadingBox
import com.example.apiapplication.ui.components.MonthCalendar
import com.example.apiapplication.ui.components.RefreshableBox
import com.example.apiapplication.ui.viewmodel.ScoresViewModel
import com.example.apiapplication.ui.viewmodel.SyncState
import com.google.gson.JsonParser

@Composable
fun ScoresScreen(
    repo: AppRepository,
    onShowError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel = viewModel { ScoresViewModel(repo) }
    val scores by viewModel.scores.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()

    LaunchedEffect(syncState) {
        val state = syncState
        if (state is SyncState.Error) onShowError(state.message)
    }

    RefreshableBox(
        isRefreshing = syncState == SyncState.Loading,
        onRefresh = viewModel::refresh
    ) {
        when {
            scores.isEmpty() && syncState == SyncState.Loading ->
                LoadingBox(modifier)

            scores.isEmpty() -> EmptyState(
                icon = Icons.Outlined.School,
                title = "No scores yet",
                subtitle = "Pull down to fetch your scores from the server",
                modifier = modifier
            )

            else -> LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "header") {
                    val avgGpa = if (scores.isEmpty()) 0.0 else {
                        scores.sumOf { it.subjectGpa } / scores.size
                    }
                    HeroHeader(
                        title = scores.firstOrNull()?.student?.replaceFirstChar { it.uppercase() } ?: "",
                        subtitle = "${scores.size} subjects - average GPA ${"%.1f".format(avgGpa)}"
                    )
                }
                items(items = scores, key = { it.subject }) { score ->
                    ScoreCard(score = score)
                }
            }
        }
    }
}

@Composable
private fun ScoreCard(
    score: ScoreEntity,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable(score.subject) { mutableStateOf(false) }

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = score.subject,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = score.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                GradeBadge(grade = score.subjectGrade)
                ExpandIcon(
                    expanded = expanded,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .clickable { expanded = !expanded }
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${score.subjectAverage}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                LinearProgressIndicator(
                    progress = { score.subjectAverage / 100f },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp),
                    strokeCap = StrokeCap.Round
                )
                Text(
                    text = "GPA ${score.subjectGpa}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(Modifier.padding(top = 16.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    AttendanceSection(attendance = score.attendance)
                    HomeworkSection(
                        homework = score.homework,
                        completedCount = score.homeworkCompletedCount,
                        totalCount = score.homeworkCount
                    )
                    SemesterSection(semesters = score.semesters)
                }
            }
        }
    }
}

@Composable
private fun AttendanceSection(
    attendance: List<Attendance>,
    modifier: Modifier = Modifier
) {
    SectionHeader(title = "Attendance")
    if (attendance.isEmpty()) {
        SectionEmpty("No attendance records")
    } else {
        val byMonth = attendance.groupBy { record ->
            record.created_at.take(7)
        }
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            byMonth.toSortedMap(compareByDescending { it }).forEach { (yearMonth, records) ->
                val year = yearMonth.substringBefore('-').toIntOrNull() ?: return@forEach
                val month = yearMonth.substringAfter('-').toIntOrNull() ?: return@forEach
                val monthName = records.firstOrNull()?.month.orEmpty()

                MonthCalendar(
                    title = if (monthName.isBlank()) yearMonth else "$monthName $year",
                    year = year,
                    month = month,
                    dayMarkers = parseDayMarkers(records)
                )
            }
        }
    }
}

private fun parseDayMarkers(records: List<Attendance>): Map<Int, AttendanceMarker> {
    val markers = mutableMapOf<Int, AttendanceMarker>()
    records.forEach { record ->
        val raw = record.attendees
        if (raw.isNullOrBlank()) {
            dayOfMonth(record.created_at)?.let { markers[it] = AttendanceMarker.ABSENT }
        } else {
            runCatching {
                val array = JsonParser.parseString(raw).asJsonArray
                array.forEach { element ->
                    val obj = element.asJsonObject
                    val date = obj.get("full_date")?.takeIf { next -> !next.isJsonNull }?.asString
                    val status = obj.get("status")?.takeIf { next -> !next.isJsonNull }?.asString
                    if (date != null && status != null) {
                        dayOfMonth(date)?.let { day ->
                            if (status.equals("present", ignoreCase = true)) {
                                markers[day] = AttendanceMarker.PRESENT
                            } else {
                                markers[day] = AttendanceMarker.ABSENT
                            }
                        }
                    }
                }
            }
        }
    }
    return markers
}

private fun dayOfMonth(date: String): Int? =
    date.split('-').getOrNull(2)?.toIntOrNull()

@Composable
private fun HomeworkSection(
    homework: List<Homework>,
    completedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    SectionHeader(title = "Homework")
    if (homework.isEmpty()) {
        SectionEmpty("No homework assigned")
    } else {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "$completedCount of $totalCount completed",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium
            )
            homework.forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = item.note.ifBlank { "Untitled homework" },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.created_at,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = if (item.is_completed) {
                            Icons.Filled.CheckCircle
                        } else {
                            Icons.Filled.RadioButtonUnchecked
                        },
                        contentDescription = if (item.is_completed) "Completed" else "Not completed",
                        tint = if (item.is_completed) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SemesterSection(
    semesters: List<Semester>,
    modifier: Modifier = Modifier
) {
    SectionHeader(title = "Semesters")
    if (semesters.isEmpty()) {
        SectionEmpty("No semester records")
    } else {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            semesters.forEach { semester ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = semester.semester_name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${semester.semester_avg}% - ${semester.semester_grade}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Spacer(Modifier.height(14.dp))
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
    )
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun SectionEmpty(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.outline,
        modifier = modifier
    )
}
