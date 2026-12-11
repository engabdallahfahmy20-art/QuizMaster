
package com.example.quizmaster.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.quizmaster.R
import com.example.quizmaster.data.remote.CourseProgressResponse
import com.example.quizmaster.data.remote.CourseProgressStudentDto

private val Blue = Color(0xFF2563EB)
private val Green = Color(0xFF16A34A)
private val Orange = Color(0xFFF59E0B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstructorProgressScreen(
    progress: CourseProgressResponse?,
    isLoading: Boolean,
    errorMessage: String,
    onRefresh: () -> Unit,
    onBackClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.student_progress_title),
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.refresh),
                            tint = colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surface
                )
            )
        }
    ) { padding ->

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = colorScheme.primary
                    )
                }
            }

            progress == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            errorMessage.ifBlank {
                                stringResource(R.string.unable_load_progress)
                            },
                            color = colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = onRefresh,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            )
                        ) {
                            Text(stringResource(R.string.try_again))
                        }
                    }
                }
            }

            else -> {
                val enrolled = progress.summary.enrolledStudents.coerceAtLeast(0)
                val started = progress.summary.startedStudents.coerceIn(0, enrolled)
                val submitted = progress.summary.submittedStudents.coerceIn(0, started)
                val inProgress = (started - submitted).coerceAtLeast(0)
                val notStarted = (enrolled - started).coerceAtLeast(0)

                val completion = if (enrolled > 0) {
                    submitted.toFloat() / enrolled.toFloat()
                } else {
                    0f
                }

                val filteredStudents = progress.students.filter { student ->
                    val matchesSearch = student.StudentName.contains(
                        searchQuery.trim(),
                        ignoreCase = true
                    )

                    val matchesFilter = when (selectedFilter) {
                        "Submitted" -> student.HasSubmitted == 1
                        "In Progress" ->
                            student.HasStarted == 1 && student.HasSubmitted != 1
                        "Not Started" ->
                            student.HasStarted != 1 && student.HasSubmitted != 1
                        else -> true
                    }

                    matchesSearch && matchesFilter
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    item {
                        DashboardHeader(
                            courseName = progress.course.CourseName,
                            enrolled = enrolled
                        )
                    }

                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AnimatedStatCard(
                                    title = stringResource(R.string.enrolled),
                                    value = enrolled,
                                    icon = {
                                        Icon(
                                            Icons.Default.Groups,
                                            contentDescription = null,
                                            tint = Blue
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )

                                AnimatedStatCard(
                                    title = stringResource(R.string.started),
                                    value = started,
                                    icon = {
                                        Icon(
                                            Icons.Default.PlayCircle,
                                            contentDescription = null,
                                            tint = Orange
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AnimatedStatCard(
                                    title = stringResource(R.string.submitted),
                                    value = submitted,
                                    icon = {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Green
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )

                                AnimatedStatCard(
                                    title = "In Progress",
                                    value = inProgress,
                                    icon = {
                                        Icon(
                                            Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = Blue
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    item {
                        CompletionCard(
                            completion = completion,
                            submitted = submitted,
                            enrolled = enrolled,
                            started = started,
                            notStarted = notStarted,
                            inProgress = inProgress
                        )
                    }

                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                stringResource(R.string.students),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onBackground
                            )

                            StudentSearchField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it }
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                listOf(
                                    "All",
                                    "Submitted",
                                    "In Progress",
                                    "Not Started"
                                ).forEach { filter ->
                                    FilterChip(
                                        selected = selectedFilter == filter,
                                        onClick = { selectedFilter = filter },
                                        label = {
                                            Text(
                                                when (filter) {
                                                    "All" -> "All"
                                                    "Submitted" ->
                                                        stringResource(R.string.submitted)
                                                    "Not Started" ->
                                                        stringResource(R.string.not_started)
                                                    else -> filter
                                                },
                                                fontSize = 11.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colorScheme.primary,
                                            selectedLabelColor = colorScheme.onPrimary,
                                            containerColor = colorScheme.surface,
                                            labelColor = colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (filteredStudents.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (progress.students.isEmpty()) {
                                        stringResource(R.string.no_students_enrolled)
                                    } else {
                                        "No students found"
                                    },
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(
                            items = filteredStudents,
                            key = { it.StudentId }
                        ) { student ->
                            StudentProgressCard(student)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    courseName: String,
    enrolled: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF172554),
                        Color(0xFF1D4ED8),
                        Color(0xFF3B82F6)
                    )
                )
            )
            .padding(20.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "INSTRUCTOR DASHBOARD",
                color = Color(0xFFBFDBFE),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )

            Text(
                courseName,
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    Icons.Default.Groups,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )

                Text(
                    "$enrolled Students Enrolled",
                    color = Color(0xFFDBEAFE),
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun AnimatedStatCard(
    title: String,
    value: Int,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    var animate by remember { mutableStateOf(false) }

    val animatedValue by animateIntAsState(
        targetValue = if (animate) value else 0,
        animationSpec = tween(durationMillis = 900),
        label = "stat_count"
    )

    LaunchedEffect(value) {
        animate = true
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }

            Text(
                animatedValue.toString(),
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Text(
                title,
                fontSize = 12.sp,
                color = colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun CompletionCard(
    completion: Float,
    submitted: Int,
    enrolled: Int,
    started: Int,
    notStarted: Int,
    inProgress: Int
) {
    val colorScheme = MaterialTheme.colorScheme

    val animatedCompletion by animateFloatAsState(
        targetValue = completion,
        animationSpec = tween(durationMillis = 1200),
        label = "completion"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Course Participation",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier.size(116.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { animatedCompletion },
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 10.dp,
                        color = Green,
                        trackColor = colorScheme.surfaceVariant
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "${(animatedCompletion * 100).toInt()}%",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )

                        Text(
                            "Completed",
                            fontSize = 10.sp,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LegendRow("Submitted", submitted, Green)
                    LegendRow("In Progress", inProgress, Blue)
                    LegendRow("Not Started", notStarted, Orange)
                }
            }

            HorizontalDivider(
                color = colorScheme.outlineVariant
            )

            ProgressBarRow(
                label = "Started",
                count = started,
                total = enrolled,
                color = Blue
            )

            ProgressBarRow(
                label = "Submitted",
                count = submitted,
                total = enrolled,
                color = Green
            )
        }
    }
}

@Composable
private fun LegendRow(
    label: String,
    count: Int,
    color: Color
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )

        Text(
            label,
            fontSize = 11.sp,
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )

        Text(
            count.toString(),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface
        )
    }
}

@Composable
private fun ProgressBarRow(
    label: String,
    count: Int,
    total: Int,
    color: Color
) {
    val colorScheme = MaterialTheme.colorScheme

    val target = if (total > 0) {
        (count.toFloat() / total).coerceIn(0f, 1f)
    } else {
        0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 1000),
        label = "progress_bar"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                label,
                color = colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )

            Text(
                "$count / $total",
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                fontSize = 13.sp
            )
        }

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = color,
            trackColor = colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun StudentSearchField(
    value: String,
    onValueChange: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                "Search students...",
                color = colorScheme.onSurfaceVariant
            )
        },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(15.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colorScheme.onSurface,
            unfocusedTextColor = colorScheme.onSurface,
            focusedBorderColor = colorScheme.primary,
            unfocusedBorderColor = colorScheme.outline,
            focusedContainerColor = colorScheme.surface,
            unfocusedContainerColor = colorScheme.surface,
            cursorColor = colorScheme.primary
        )
    )
}

@Composable
private fun StudentProgressCard(
    student: CourseProgressStudentDto
) {
    val colorScheme = MaterialTheme.colorScheme

    val isSubmitted = student.HasSubmitted == 1
    val isStarted = student.HasStarted == 1

    val status = when {
        isSubmitted -> "Submitted"
        isStarted -> "In Progress"
        else -> "Not Started"
    }

    val statusColor = when {
        isSubmitted -> Green
        isStarted -> Blue
        else -> Orange
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    student.StudentName.firstOrNull()?.uppercase() ?: "?",
                    color = colorScheme.onPrimaryContainer,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    student.StudentName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = colorScheme.onSurface
                )

                Text(
                    text = stringResource(
                        R.string.attempts_count,
                        student.TotalAttempts
                    ) + " • " + stringResource(
                        R.string.submitted_count,
                        student.SubmittedAttempts
                    ),
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )

                Text(
                    status,
                    color = statusColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )
        }
    }
}
