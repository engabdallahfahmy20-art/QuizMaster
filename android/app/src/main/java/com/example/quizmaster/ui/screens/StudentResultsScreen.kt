
package com.example.quizmaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.R
import com.example.quizmaster.data.remote.StudentResultDto
import androidx.compose.ui.res.stringResource
import java.util.Locale

private val ResultsGreen = Color(0xFF159B78)
private val ResultsRed = Color(0xFFE05252)
private val ResultsOrange = Color(0xFFD99A22)

private enum class ResultsFilter {
    ALL, PASSED, FAILED, PENDING
}

private enum class AttemptStatus {
    PASSED, FAILED, PENDING
}

private fun getAttemptStatus(result: StudentResultDto): AttemptStatus {
    if (
        result.Score == null ||
        result.GradingStatus.equals("Pending", ignoreCase = true)
    ) {
        return AttemptStatus.PENDING
    }

    return if (
        result.TotalPoints > 0 &&
        result.Score >= result.TotalPoints * 0.5
    ) {
        AttemptStatus.PASSED
    } else {
        AttemptStatus.FAILED
    }
}

private fun formatResultNumber(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}

@Composable
fun StudentResultsScreen(
    results: List<StudentResultDto>,
    loading: Boolean,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onHomeClick: () -> Unit = {},
    onCoursesClick: () -> Unit = {},
    onQuizzesClick: () -> Unit = {},
    onResultsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onAccountClick: () -> Unit = {}
) {
    var selectedFilter by remember {
        mutableStateOf(ResultsFilter.ALL)
    }

    val colorScheme = MaterialTheme.colorScheme

    val gradedResults = results.filter {
        getAttemptStatus(it) != AttemptStatus.PENDING &&
                it.TotalPoints > 0
    }

    val averageScore = if (gradedResults.isNotEmpty()) {
        gradedResults.map {
            (it.Score!! / it.TotalPoints) * 100.0
        }.average()
    } else {
        0.0
    }

    val passedCount = results.count {
        getAttemptStatus(it) == AttemptStatus.PASSED
    }

    val failedCount = results.count {
        getAttemptStatus(it) == AttemptStatus.FAILED
    }

    val pendingCount = results.count {
        getAttemptStatus(it) == AttemptStatus.PENDING
    }

    val filteredResults = results.filter { result ->
        when (selectedFilter) {
            ResultsFilter.ALL -> true
            ResultsFilter.PASSED ->
                getAttemptStatus(result) == AttemptStatus.PASSED

            ResultsFilter.FAILED ->
                getAttemptStatus(result) == AttemptStatus.FAILED

            ResultsFilter.PENDING ->
                getAttemptStatus(result) == AttemptStatus.PENDING
        }
    }

    Scaffold(
        containerColor = colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                NavigationBarItem(
                    selected = false,
                    onClick = onHomeClick,
                    icon = { Text("⌂", fontSize = 23.sp) },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colorScheme.primary,
                        selectedTextColor = colorScheme.primary,
                        unselectedIconColor = colorScheme.onSurfaceVariant,
                        unselectedTextColor = colorScheme.onSurfaceVariant,
                        indicatorColor = colorScheme.primaryContainer
                    )
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onCoursesClick,
                    icon = { Text("▤", fontSize = 21.sp) },
                    label = { Text("Courses") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colorScheme.primary,
                        selectedTextColor = colorScheme.primary,
                        unselectedIconColor = colorScheme.onSurfaceVariant,
                        unselectedTextColor = colorScheme.onSurfaceVariant,
                        indicatorColor = colorScheme.primaryContainer
                    )
                )

                NavigationBarItem(
                    selected = true,
                    onClick = onResultsClick,
                    icon = { Text("▥", fontSize = 21.sp) },
                    label = { Text("Results") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colorScheme.primary,
                        selectedTextColor = colorScheme.primary,
                        unselectedIconColor = colorScheme.onSurfaceVariant,
                        unselectedTextColor = colorScheme.onSurfaceVariant,
                        indicatorColor = colorScheme.primaryContainer
                    )
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onSettingsClick,
                    icon = { Text("⚙", fontSize = 21.sp) },
                    label = { Text("Settings") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colorScheme.primary,
                        selectedTextColor = colorScheme.primary,
                        unselectedIconColor = colorScheme.onSurfaceVariant,
                        unselectedTextColor = colorScheme.onSurfaceVariant,
                        indicatorColor = colorScheme.primaryContainer
                    )
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onAccountClick,
                    icon = {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = "Account"
                        )
                    },
                    label = {
                        Text(
                            text = "Account",
                            modifier = Modifier.offset(y = 3.dp)
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colorScheme.primary,
                        selectedTextColor = colorScheme.primary,
                        unselectedIconColor = colorScheme.onSurfaceVariant,
                        unselectedTextColor = colorScheme.onSurfaceVariant,
                        indicatorColor = colorScheme.primaryContainer
                    )
                )
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBackClick) {
                    Text(
                        text = "← Back",
                        color = colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                TextButton(
                    onClick = onRefresh,
                    enabled = !loading
                ) {
                    Text(
                        text = "↻ Refresh",
                        color = colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.my_results),
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Review your quiz history and track your achievements.",
                fontSize = 13.sp,
                color = colorScheme.onSurfaceVariant,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (loading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = colorScheme.primary,
                    trackColor = colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Initial loading
            if (loading && results.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colorScheme.primary)
                }
            } else {

                // Results Overview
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "RESULTS OVERVIEW",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurfaceVariant,
                            letterSpacing = 0.8.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (gradedResults.isEmpty()) {
                                        "--"
                                    } else {
                                        String.format(
                                            Locale.US,
                                            "%.0f%%",
                                            averageScore
                                        )
                                    },
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )

                                Text(
                                    text = "Average Score",
                                    fontSize = 13.sp,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "★",
                                    modifier = Modifier.padding(
                                        horizontal = 16.dp,
                                        vertical = 12.dp
                                    ),
                                    fontSize = 27.sp,
                                    color = colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(17.dp))

                        HorizontalDivider(color = colorScheme.outlineVariant)

                        Spacer(modifier = Modifier.height(15.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OverviewItem(
                                label = "Total Attempts",
                                value = results.size.toString()
                            )

                            OverviewItem(
                                label = "Graded",
                                value = gradedResults.size.toString()
                            )

                            OverviewItem(
                                label = "Pending",
                                value = pendingCount.toString()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Status Cards
                Text(
                    text = "Your Achievements",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(13.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatusSummaryCard(
                        title = "Passed",
                        value = passedCount.toString(),
                        symbol = "✓",
                        accent = ResultsGreen,
                        modifier = Modifier.weight(1f)
                    )

                    StatusSummaryCard(
                        title = "Failed",
                        value = failedCount.toString(),
                        symbol = "×",
                        accent = ResultsRed,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // History Header
                Text(
                    text = "Quiz History",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Filters
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == ResultsFilter.ALL,
                        onClick = { selectedFilter = ResultsFilter.ALL },
                        label = { Text("All (${results.size})") }
                    )

                    FilterChip(
                        selected = selectedFilter == ResultsFilter.PASSED,
                        onClick = { selectedFilter = ResultsFilter.PASSED },
                        label = { Text("Passed ($passedCount)") }
                    )

                    FilterChip(
                        selected = selectedFilter == ResultsFilter.FAILED,
                        onClick = { selectedFilter = ResultsFilter.FAILED },
                        label = { Text("Failed ($failedCount)") }
                    )

                    FilterChip(
                        selected = selectedFilter == ResultsFilter.PENDING,
                        onClick = { selectedFilter = ResultsFilter.PENDING },
                        label = { Text("Pending ($pendingCount)") }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (filteredResults.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (results.isEmpty()) "▤" else "⌕",
                                fontSize = 36.sp,
                                color = colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = if (results.isEmpty()) {
                                    stringResource(R.string.no_results_available)
                                } else {
                                    "No ${selectedFilter.name.lowercase()} results"
                                },
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                                fontSize = 15.sp
                            )

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = if (results.isEmpty()) {
                                    "Your submitted quizzes will appear here."
                                } else {
                                    "Try selecting another filter."
                                },
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    filteredResults.forEach { result ->
                        ResultHistoryCard(result = result)

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun OverviewItem(
    label: String,
    value: String
) {
    val colorScheme = MaterialTheme.colorScheme

    Column {
        Text(
            text = value,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface
        )

        Text(
            text = label,
            fontSize = 11.sp,
            color = colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatusSummaryCard(
    title: String,
    value: String,
    symbol: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = accent.copy(alpha = 0.10f)
            ) {
                Box(
                    modifier = Modifier.size(36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = symbol,
                        color = accent,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = value,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Text(
                text = title,
                fontSize = 12.sp,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ResultHistoryCard(
    result: StudentResultDto
) {
    val colorScheme = MaterialTheme.colorScheme

    val status = getAttemptStatus(result)

    val statusColor = when (status) {
        AttemptStatus.PASSED -> ResultsGreen
        AttemptStatus.FAILED -> ResultsRed
        AttemptStatus.PENDING -> ResultsOrange
    }

    val statusText = when (status) {
        AttemptStatus.PASSED -> "PASSED"
        AttemptStatus.FAILED -> "FAILED"
        AttemptStatus.PENDING -> "PENDING"
    }

    val hasValidScore = result.Score != null &&
            result.TotalPoints > 0 &&
            status != AttemptStatus.PENDING

    val percentage = if (hasValidScore) {
        (result.Score!! / result.TotalPoints * 100.0)
            .coerceIn(0.0, 100.0)
    } else {
        0.0
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(17.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.primaryContainer
                ) {
                    Box(
                        modifier = Modifier.size(43.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "▤",
                            fontSize = 22.sp,
                            color = colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = result.Title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = result.CourseName,
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Attempt #${result.AttemptId}",
                        fontSize = 11.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusColor.copy(alpha = 0.11f)
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = colorScheme.outlineVariant)

            Spacer(modifier = Modifier.height(13.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Submitted",
                        fontSize = 11.sp,
                        color = colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = result.SubmittedAt ?: "Date unavailable",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurface
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Score",
                        fontSize = 11.sp,
                        color = colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (hasValidScore) {
                            "${formatResultNumber(result.Score!!)} / ${formatResultNumber(result.TotalPoints)}"
                        } else {
                            "Awaiting grading"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            if (hasValidScore) {
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Performance",
                        fontSize = 11.sp,
                        color = colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = String.format(
                            Locale.US,
                            "%.1f%%",
                            percentage
                        ),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }

                Spacer(modifier = Modifier.height(7.dp))

                LinearProgressIndicator(
                    progress = { (percentage / 100.0).toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp),
                    color = statusColor,
                    trackColor = colorScheme.surfaceVariant
                )
            } else {
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Your result will be available after grading.",
                    fontSize = 11.sp,
                    color = ResultsOrange
                )
            }
        }
    }
}
