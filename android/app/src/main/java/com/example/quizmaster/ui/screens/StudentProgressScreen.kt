
package com.example.quizmaster.ui.screens

import com.example.quizmaster.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.data.remote.StudentResultDto
import java.util.Locale
import com.example.quizmaster.ui.theme.ProgressBlue
import com.example.quizmaster.ui.theme.ProgressPurple
import com.example.quizmaster.ui.theme.ProgressGreen
import com.example.quizmaster.ui.theme.ProgressOrange
import com.example.quizmaster.ui.theme.ResultsRed

@Composable
fun StudentProgressScreen(
    results: List<StudentResultDto>,
    loading: Boolean,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    // All attempts are retained for attempt-level statistics.
    val gradedResults = results.filter {
        !it.IsViolation &&
                it.Score != null &&
                it.TotalPoints > 0 &&
                !it.GradingStatus.equals("Pending", ignoreCase = true)
    }

// Latest attempt determines the current quiz outcome.
    val latestResults = results
        .groupBy { it.QuizId }
        .values
        .mapNotNull { attempts ->
            attempts.maxByOrNull { it.AttemptId }
        }

    val latestGradedResults = latestResults.filter {
        !it.IsViolation &&
                it.Score != null &&
                it.TotalPoints > 0 &&
                !it.GradingStatus.equals("Pending", ignoreCase = true)
    }

    val averageScore = if (latestGradedResults.isNotEmpty()) {
        latestGradedResults.map {
            ((it.Score!! / it.TotalPoints) * 100.0)
                .coerceIn(0.0, 100.0)
        }.average()
    } else {
        0.0
    }

    val passedQuizzes = latestResults.count { result ->
        !result.IsViolation &&
                result.Score != null &&
                result.TotalPoints > 0 &&
                !result.GradingStatus.equals("Pending", ignoreCase = true) &&
                result.Score >= result.TotalPoints * 0.5
    }

    // Pending is a quiz-level metric: only the latest attempt per quiz counts.
    val pendingCount = latestResults.count {
        !it.IsViolation && (
                it.Score == null ||
                        it.GradingStatus.equals("Pending", ignoreCase = true)
                )
    }
    val violationCount = results.count {
        it.IsViolation
    }

    val trendResults = results
            .filter { result ->
        result.IsViolation ||
                (
                        result.Score != null &&
                                result.TotalPoints > 0 &&
                                !result.GradingStatus.equals("Pending", ignoreCase = true)
                        )
    }
        .take(7)
        .reversed()

    val trendScores = trendResults.map { result ->
        if (result.IsViolation) {
            0f
        } else {
            ((result.Score!! / result.TotalPoints) * 100.0)
                .coerceIn(0.0, 100.0)
                .toFloat()
        }
    }

    val averageText = if (latestGradedResults.isEmpty()) {
        "--"
    } else {
        String.format(Locale.US, "%.0f%%", averageScore)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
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
            text = stringResource(R.string.my_progress),
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = stringResource(R.string.student_progress_subtitle),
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
                color = colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Overall Performance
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.overall_performance),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurfaceVariant,
                        letterSpacing = 0.8.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = averageText,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = if (gradedResults.isEmpty()) {
                            stringResource(R.string.no_graded_attempts)
                        } else {
                            stringResource(R.string.average_score_graded)
                        },
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                ProgressRing(
                    progress = (averageScore / 100.0).toFloat(),
                    displayValue = averageText
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.performance_overview),
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(13.dp))

        // Statistics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProgressMetricCard(
                title = stringResource(R.string.total_attempts),
                value = results.size.toString(),
                symbol = "▤",
                accentColor = ProgressBlue,
                modifier = Modifier.weight(1f)
            )

            ProgressMetricCard(
                title = stringResource(R.string.passed_quizzes),
                value = passedQuizzes.toString(),
                symbol = "✓",
                accentColor = ProgressGreen,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProgressMetricCard(
                title = stringResource(R.string.graded_attempts),
                value = gradedResults.size.toString(),
                symbol = "★",
                accentColor = ProgressPurple,
                modifier = Modifier.weight(1f)
            )

            ProgressMetricCard(
                title = stringResource(R.string.pending_review),
                value = pendingCount.toString(),
                symbol = "◷",
                accentColor = ProgressOrange,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProgressMetricCard(
                title = stringResource(R.string.cheating_violations),
                value = violationCount.toString(),
                symbol = "!",
                accentColor = ResultsRed,
                modifier = Modifier.fillMaxWidth()
            )
        }


        Spacer(modifier = Modifier.height(25.dp))

        // Performance Trend
        Text(
            text = stringResource(R.string.performance_trend),
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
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
                    .padding(18.dp)
            ) {
                Text(
                    text = stringResource(R.string.latest_graded_scores),
                    fontSize = 13.sp,
                    color = colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(18.dp))

                if (trendScores.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.performance_chart_empty),
                            color = colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                    }
                } else {
                    PerformanceChart(
                        scores = trendScores,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.older_attempts),
                            fontSize = 11.sp,
                            color = colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = stringResource(R.string.latest_attempts),
                            fontSize = 11.sp,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Motivation
        val motivation = when {
            latestGradedResults.isEmpty() ->
                stringResource(R.string.complete_quiz_track_progress)

            averageScore >= 85 ->
                stringResource(R.string.feedback_excellent)

            averageScore >= 70 ->
                stringResource(R.string.feedback_great)

            averageScore >= 50 ->
                stringResource(R.string.feedback_good)

            else ->
                stringResource(R.string.feedback_encouragement)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = colorScheme.primaryContainer
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 0.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = stringResource(R.string.keep_going),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = motivation,
                    fontSize = 13.sp,
                    color = colorScheme.onPrimaryContainer,
                    lineHeight = 21.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))
    }
}

@Composable
private fun ProgressRing(
    progress: Float,
    displayValue: String
) {
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier.size(112.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(7.dp)
        ) {
            val strokeWidth = 10.dp.toPx()

            drawArc(
                color = colorScheme.surfaceVariant,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round
                )
            )

            drawArc(
                color = ProgressBlue,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round
                )
            )
        }

        Text(
            text = displayValue,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface
        )
    }
}

@Composable
private fun ProgressMetricCard(
    title: String,
    value: String,
    symbol: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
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
                .padding(15.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = accentColor.copy(alpha = 0.10f)
            ) {
                Box(
                    modifier = Modifier.size(36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = symbol,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = value,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = title,
                fontSize = 11.sp,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PerformanceChart(
    scores: List<Float>,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Canvas(modifier = modifier) {
        val leftPadding = 8.dp.toPx()
        val rightPadding = 8.dp.toPx()
        val topPadding = 12.dp.toPx()
        val bottomPadding = 12.dp.toPx()

        val chartWidth = size.width - leftPadding - rightPadding
        val chartHeight = size.height - topPadding - bottomPadding

        // Horizontal grid lines
        for (i in 0..4) {
            val y = topPadding + chartHeight * i / 4f

            drawLine(
                color = colorScheme.outlineVariant,
                start = Offset(leftPadding, y),
                end = Offset(size.width - rightPadding, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        if (scores.isEmpty()) return@Canvas

        val points = scores.mapIndexed { index, score ->
            val x = if (scores.size == 1) {
                leftPadding + chartWidth / 2f
            } else {
                leftPadding + chartWidth * index / (scores.size - 1).toFloat()
            }

            val y = topPadding + chartHeight *
                    (1f - score.coerceIn(0f, 100f) / 100f)

            Offset(x, y)
        }

        if (points.size > 1) {
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)

                points.drop(1).forEach { point ->
                    lineTo(point.x, point.y)
                }
            }

            drawPath(
                path = path,
                color = ProgressBlue,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )
        }

        points.forEach { point ->
            drawCircle(
                color = colorScheme.surface,
                radius = 6.dp.toPx(),
                center = point
            )

            drawCircle(
                color = ProgressBlue,
                radius = 4.dp.toPx(),
                center = point
            )
        }
    }
}
