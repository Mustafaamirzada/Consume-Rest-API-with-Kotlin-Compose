package com.example.apiapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.apiapplication.data.api.ApiClient
import com.example.apiapplication.data.db.CourseEntity
import com.example.apiapplication.data.repository.AppRepository
import com.example.apiapplication.ui.components.EmptyState
import com.example.apiapplication.ui.components.HeroHeader
import com.example.apiapplication.ui.components.LoadingBox
import com.example.apiapplication.ui.components.RefreshableBox
import com.example.apiapplication.ui.viewmodel.CoursesViewModel
import com.example.apiapplication.ui.viewmodel.SyncState

@Composable
fun CoursesScreen(
    repo: AppRepository,
    onShowError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel = viewModel { CoursesViewModel(repo) }
    val courses by viewModel.courses.collectAsStateWithLifecycle()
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
            courses.isEmpty() && syncState == SyncState.Loading ->
                LoadingBox(modifier)

            courses.isEmpty() -> EmptyState(
                icon = Icons.Outlined.AutoStories,
                title = "No courses yet",
                subtitle = "Pull down to fetch new courses from the server",
                modifier = modifier
            )

            else -> LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "header") {
                    HeroHeader(
                        title = "New Courses",
                        subtitle = "${courses.size} courses available for enrollment"
                    )
                }
                items(items = courses, key = { it.id }) { course ->
                    CourseCard(course = course)
                }
            }
        }
    }
}

@Composable
private fun CourseCard(
    course: CourseEntity,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Image,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.Center)
                )
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(ApiClient.BASE_URL + course.imagePath.removePrefix("/"))
                        .crossfade(true)
                        .build(),
                    contentDescription = course.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                            )
                        )
                )

                Text(
                    text = course.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                )

                AssistChip(
                    onClick = {},
                    label = { Text(course.startAt, style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 8.dp)
                )
            }

            Column(Modifier.padding(16.dp)) {
                Text(
                    text = course.category,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = course.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
