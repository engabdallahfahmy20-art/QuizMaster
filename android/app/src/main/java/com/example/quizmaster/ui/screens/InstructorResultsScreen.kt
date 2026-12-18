
package com.example.quizmaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.quizmaster.R
import com.example.quizmaster.data.remote.InstructorResultDto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import com.example.quizmaster.ui.theme.ResultsBlue

@Composable
fun InstructorResultsScreen(
    results: List<InstructorResultDto>,
    loading: Boolean,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
    ) {

        // Header
        Surface(
            color = colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = colorScheme.onSurface
                    )
                }

                Spacer(Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.student_results),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )

                    Text(
                        text = stringResource(R.string.qm_review_student_submissions),
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onRefresh,
                    enabled = !loading
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.refresh),
                        tint = ResultsBlue
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
        ) {

            Spacer(Modifier.height(20.dp))

            // Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ResultsBlue
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.all_submissions),
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = results.size.toString(),
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = stringResource(R.string.qm_total_student_submissions),
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .background(
                                Color.White.copy(alpha = 0.16f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.AssignmentTurnedIn,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Section Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.all_submissions),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )

                    Text(
                        text = stringResource(R.string.qm_student_quiz_attempts_scores),
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = colorScheme.primaryContainer
                ) {
                    Text(
                        text = results.size.toString(),
                        modifier = Modifier.padding(
                            horizontal = 13.dp,
                            vertical = 6.dp
                        ),
                        color = colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            when {

                // Loading
                loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = colorScheme.primary
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = stringResource(R.string.qm_loading_results),
                                color = colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // Empty Results
                results.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(65.dp)
                                        .background(
                                            colorScheme.primaryContainer,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.AssignmentTurnedIn,
                                        contentDescription = null,
                                        tint = colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }

                                Spacer(Modifier.height(14.dp))

                                Text(
                                    text = stringResource(
                                        R.string.no_student_results
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface,
                                    fontSize = 16.sp
                                )

                                Spacer(Modifier.height(6.dp))

                                Text(
                                    text = stringResource(R.string.qm_submissions_appear_here),
                                    color = colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Results List
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(results) { result ->

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = colorScheme.surface
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    colorScheme.outlineVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {

                                    // Student Information
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(43.dp)
                                                .background(
                                                    colorScheme.primaryContainer,
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Person,
                                                contentDescription = null,
                                                tint = colorScheme.onPrimaryContainer
                                            )
                                        }

                                        Spacer(Modifier.width(12.dp))

                                        Column(
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = result.StudentName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = colorScheme.onSurface
                                            )

                                            Text(
                                                text = result.Title,
                                                color = colorScheme.primary,
                                                fontSize = 12.sp
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    R.string.score_label,
                                                    result.Score?.toString() ?: "--"
                                                ),
                                                modifier = Modifier.padding(
                                                    horizontal = 10.dp,
                                                    vertical = 7.dp
                                                ),
                                                color = colorScheme.onPrimaryContainer,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }

                                    Spacer(Modifier.height(16.dp))

                                    HorizontalDivider(
                                        color = colorScheme.outlineVariant
                                    )

                                    Spacer(Modifier.height(14.dp))

                                    // Course
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.School,
                                            contentDescription = null,
                                            tint = colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(17.dp)
                                        )

                                        Spacer(Modifier.width(8.dp))

                                        Text(
                                            text = stringResource(
                                                R.string.course_label,
                                                result.CourseName
                                            ),
                                            color = colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp
                                        )
                                    }

                                    Spacer(Modifier.height(9.dp))

                                    // Actual Quiz Duration
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Timer,
                                            contentDescription = null,
                                            tint = colorScheme.primary,
                                            modifier = Modifier.size(17.dp)
                                        )

                                        Spacer(Modifier.width(8.dp))

                                        Text(
                                            text = stringResource(
                                                R.string.time_taken_format,
                                                calculateQuizDuration(
                                                    result.StartedAt,
                                                    result.SubmittedAt
                                                )
                                            ),
                                            color = colorScheme.onSurface,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    Spacer(Modifier.height(12.dp))

                                    // Submission Date and Time
                                    Text(
                                        text = stringResource(
                                            R.string.submitted_label,
                                            result.SubmittedAt ?: "--"
                                        ),
                                        color = colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Calculate actual time taken by student - API 24 compatible
private fun calculateQuizDuration(
    startedAt: String?,
    submittedAt: String?
): String {

    if (startedAt.isNullOrBlank() || submittedAt.isNullOrBlank()) {
        return "--"
    }

    return try {
        val start = parseQuizDate(startedAt)
        val end = parseQuizDate(submittedAt)

        val totalSeconds = (end - start) / 1000L

        if (totalSeconds < 0) return "--"

        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m ${seconds}s"
            else -> "${seconds}s"
        }

    } catch (e: Exception) {
        "--"
    }
}

// Parse backend dates - API 24 compatible
private fun parseQuizDate(value: String): Long {

    val formats = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSS",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd HH:mm:ss"
    )

    for (format in formats) {
        try {
            val formatter = SimpleDateFormat(
                format,
                Locale.US
            )

            formatter.isLenient = false

            if (format.endsWith("'Z'")) {
                formatter.timeZone = TimeZone.getTimeZone("UTC")
            }

            val date: Date? = formatter.parse(value)

            if (date != null) {
                return date.time
            }

        } catch (e: Exception) {
            // Try the next date format
        }
    }

    throw IllegalArgumentException("Unsupported date format")
}
