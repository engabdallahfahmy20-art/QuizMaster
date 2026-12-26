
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
import com.example.quizmaster.ui.theme.ResultsGreen
import com.example.quizmaster.ui.theme.ResultsRed
import com.example.quizmaster.ui.theme.ResultsOrange

private enum class AttemptStatus {
    PASSED, FAILED, PENDING,VIOLATION
}

private fun getAttemptStatus(result: StudentResultDto): AttemptStatus {
    if (result.IsViolation) {
        return AttemptStatus.VIOLATION
    }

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
    selectedFilter: String,
    onFilterChange: (String) -> Unit,
    onHomeClick: () -> Unit = {},
    onCoursesClick: () -> Unit = {},
    onQuizzesClick: () -> Unit = {},
    onResultsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onAccountClick: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme

// Latest attempt determines the current status of each quiz.
    val latestResults = results
        .groupBy { it.QuizId }
        .values
        .mapNotNull { attempts ->
            attempts.maxByOrNull { it.AttemptId }
        }

// Attempt-level metrics: retries are counted separately.
    val gradedResults = results.filter {
        getAttemptStatus(it) != AttemptStatus.PENDING &&
                getAttemptStatus(it) != AttemptStatus.VIOLATION &&
                it.TotalPoints > 0
    }

// Latest graded result per quiz, for current performance.
    val latestGradedResults = latestResults.filter {
        getAttemptStatus(it) != AttemptStatus.PENDING &&
                getAttemptStatus(it) != AttemptStatus.VIOLATION &&
                it.TotalPoints > 0
    }

    val averageScore = if (latestGradedResults.isNotEmpty()) {
        latestGradedResults.map {
            (it.Score!! / it.TotalPoints) * 100.0
        }.average()
    } else {
        0.0
    }

// Quiz-level counters: latest attempt only.
    val passedCount = latestResults.count {
        getAttemptStatus(it) == AttemptStatus.PASSED
    }

    val failedCount = latestResults.count {
        getAttemptStatus(it) == AttemptStatus.FAILED ||
                getAttemptStatus(it) == AttemptStatus.VIOLATION
    }

// Pending is a quiz-level metric: only the latest attempt per quiz counts.
    val pendingCount = latestResults.count {
        !it.IsViolation &&
                getAttemptStatus(it) == AttemptStatus.PENDING
    }

    val filteredResults = when (selectedFilter) {
        "ALL" -> results

        "PASSED" -> latestResults.filter {
            getAttemptStatus(it) == AttemptStatus.PASSED
        }

        "FAILED" -> latestResults.filter {
            getAttemptStatus(it) == AttemptStatus.FAILED ||
                    getAttemptStatus(it) == AttemptStatus.VIOLATION
        }

        "PENDING" -> latestResults.filter {
            getAttemptStatus(it) == AttemptStatus.PENDING
        }

        "VIOLATION" -> latestResults.filter {
            getAttemptStatus(it) == AttemptStatus.VIOLATION
        }

        else -> results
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
                    label = { Text(stringResource(R.string.home)) },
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
                    label = { Text(stringResource(R.string.courses)) },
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
                    label = { Text(stringResource(R.string.results)) },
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
                    label = { Text(stringResource(R.string.settings)) },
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
                            contentDescription = stringResource(R.string.account)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.account),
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
                        text = stringResource(R.string.student_back),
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
                        text = stringResource(R.string.refresh),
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
                text = stringResource(R.string.student_results_subtitle),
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
                            text = stringResource(R.string.results_overview),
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
                                    text = stringResource(R.string.average_score),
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
                                label = stringResource(R.string.total_attempts),
                                value = results.size.toString()
                            )

                            OverviewItem(
                                label = stringResource(R.string.graded),
                                value = gradedResults.size.toString()
                            )

                            OverviewItem(
                                label = stringResource(R.string.pending_label),
                                value = pendingCount.toString()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Status Cards
                Text(
                    text = stringResource(R.string.your_achievements),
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
                        title = stringResource(R.string.passed),
                        value = passedCount.toString(),
                        symbol = "✓",
                        accent = ResultsGreen,
                        modifier = Modifier.weight(1f)
                    )

                    StatusSummaryCard(
                        title = stringResource(R.string.failed),
                        value = failedCount.toString(),
                        symbol = "×",
                        accent = ResultsRed,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // History Header
                Text(
                    text = stringResource(R.string.quiz_history),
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
                        selected = selectedFilter == "ALL",
                        onClick = { onFilterChange("ALL") },
                        label = { Text(stringResource(R.string.all_results_count, results.size)) }
                    )

                    FilterChip(
                        selected = selectedFilter == "PASSED",
                        onClick = { onFilterChange("PASSED") },
                        label = { Text(stringResource(R.string.passed_results_count, passedCount)) }
                    )

                    FilterChip(
                        selected = selectedFilter == "FAILED",
                        onClick = { onFilterChange("FAILED") },
                        label = { Text(stringResource(R.string.failed_results_count, failedCount)) }
                    )

                    FilterChip(
                        selected = selectedFilter == "PENDING",
                        onClick = { onFilterChange("PENDING") },
                        label = { Text(stringResource(R.string.pending_results_count, pendingCount)) }
                    )

                    FilterChip(
                        selected = selectedFilter == "VIOLATION",
                        onClick = { onFilterChange("VIOLATION") },
                        label = { Text(stringResource(R.string.disqualified)) }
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
                                    stringResource(R.string.no_filtered_results)
                                },
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                                fontSize = 15.sp
                            )

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = if (results.isEmpty()) {
                                    stringResource(R.string.submitted_quizzes_empty)
                                } else {
                                    stringResource(R.string.try_another_filter)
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
        AttemptStatus.VIOLATION -> ResultsRed
    }
    val statusText = when (status) {
        AttemptStatus.PASSED -> stringResource(R.string.passed_upper)
        AttemptStatus.FAILED -> stringResource(R.string.failed_upper)
        AttemptStatus.PENDING -> stringResource(R.string.pending_upper)
        AttemptStatus.VIOLATION -> stringResource(R.string.disqualified)
    }

    val hasValidScore = result.Score != null &&
            result.TotalPoints > 0 &&
            status != AttemptStatus.PENDING &&
            status != AttemptStatus.VIOLATION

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
                        text = stringResource(R.string.attempt_number, result.AttemptId),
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
                        text = stringResource(R.string.submitted),
                        fontSize = 11.sp,
                        color = colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = result.SubmittedAt ?: stringResource(R.string.date_unavailable),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurface
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = stringResource(R.string.score),
                        fontSize = 11.sp,
                        color = colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = when {
                        status == AttemptStatus.VIOLATION ->
                            stringResource(R.string.disqualified)

                        hasValidScore ->
                            "${formatResultNumber(result.Score!!)} / ${formatResultNumber(result.TotalPoints)}"

                        else ->
                            stringResource(R.string.awaiting_grading)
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
                        text = stringResource(R.string.performance),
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
            } else if (status == AttemptStatus.VIOLATION) {
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.cheating_violation_message),
                    fontSize = 12.sp,
                    color = ResultsRed,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.result_after_grading),
                    fontSize = 11.sp,
                    color = ResultsOrange
                )
            }
        }
    }
}
