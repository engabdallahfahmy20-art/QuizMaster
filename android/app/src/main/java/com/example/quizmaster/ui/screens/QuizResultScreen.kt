
package com.example.quizmaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.quizmaster.R

@Composable
fun QuizResultScreen(
    quizTitle: String,
    score: Double,
    totalPoints: Double,
    passed: Boolean,
    status: String,
    attemptsRemaining: Int,
    onBackClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    val isPending = status.equals("Pending", ignoreCase = true)
    val isPassed = status.equals("Passed", ignoreCase = true)

    val primaryColor = colorScheme.primary

    val statusColor = when {
        isPending -> colorScheme.secondary
        isPassed -> colorScheme.tertiary
        else -> colorScheme.error
    }

    val statusBackground = when {
        isPending -> colorScheme.secondaryContainer
        isPassed -> colorScheme.tertiaryContainer
        else -> colorScheme.errorContainer
    }

    val statusTextColor = when {
        isPending -> colorScheme.onSecondaryContainer
        isPassed -> colorScheme.onTertiaryContainer
        else -> colorScheme.onErrorContainer
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Box(
            modifier = Modifier
                .size(110.dp)
                .background(statusBackground, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when {
                    isPending -> Icons.Default.HourglassTop
                    isPassed -> Icons.Default.EmojiEvents
                    else -> Icons.Default.Cancel
                },
                contentDescription = null,
                tint = statusColor,
                modifier = Modifier.size(65.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = when {
                isPending -> stringResource(R.string.waiting_for_grading_title)
                isPassed -> stringResource(R.string.quiz_passed)
                else -> stringResource(R.string.quiz_failed)
            },
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = statusColor
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (isPending) {
            Text(
                text = stringResource(R.string.answers_submitted_successfully),
                fontSize = 16.sp,
                color = colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.waiting_instructor_essay),
                fontSize = 14.sp,
                color = colorScheme.onSurfaceVariant
            )

        } else if (!isPassed) {
            Text(
                text = if (attemptsRemaining > 0) {
                    stringResource(
                        R.string.retries_remaining,
                        attemptsRemaining
                    )
                } else {
                    stringResource(R.string.all_attempts_used)
                },
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = statusColor
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = quizTitle,
            fontSize = 17.sp,
            color = colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 4.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                if (isPending) {
                    Icon(
                        imageVector = Icons.Default.HourglassTop,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(45.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.pending),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = stringResource(R.string.quiz_waiting_grading),
                        fontSize = 15.sp,
                        color = colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(R.string.final_result_after_grading),
                        fontSize = 14.sp,
                        color = colorScheme.onSurfaceVariant
                    )

                } else {

                    Icon(
                        imageVector = if (isPassed) {
                            Icons.Default.CheckCircle
                        } else {
                            Icons.Default.Cancel
                        },
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(38.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isPassed) {
                            stringResource(R.string.passed)
                        } else {
                            stringResource(R.string.failed)
                        },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.your_score),
                        fontSize = 18.sp,
                        color = colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "$score / $totalPoints",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )

                    Text(
                        text = stringResource(R.string.points),
                        fontSize = 13.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryColor,
                contentColor = colorScheme.onPrimary
            )
        ) {
            Text(
                text = stringResource(R.string.back_to_quizzes),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
