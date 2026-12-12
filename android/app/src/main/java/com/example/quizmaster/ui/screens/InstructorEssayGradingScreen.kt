
package com.example.quizmaster.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.quizmaster.R
import com.example.quizmaster.data.remote.EssayAnswerDetailDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstructorEssayGradingScreen(
    answers: List<EssayAnswerDetailDto>,
    isLoading: Boolean,
    isSaving: Boolean,
    onGrade: (EssayAnswerDetailDto, Double) -> Unit,
    onRefresh: () -> Unit,
    onBackClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.essay_answers_grading),
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text(
                            text = stringResource(R.string.back),
                            color = colorScheme.primary
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = onRefresh,
                        enabled = !isLoading && !isSaving
                    ) {
                        Text(
                            text = stringResource(R.string.refresh),
                            color = colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surface,
                    titleContentColor = colorScheme.onSurface,
                    navigationIconContentColor = colorScheme.primary,
                    actionIconContentColor = colorScheme.primary
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            if (answers.isNotEmpty()) {
                Text(
                    text = answers.first().StudentName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = answers.first().QuizTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = colorScheme.primary
                        )
                    }
                }

                answers.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_essay_answers),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = answers,
                            key = { it.QuestionId }
                        ) { answer ->

                            var pointsText by remember(answer.QuestionId) {
                                mutableStateOf(
                                    if (answer.IsGraded) {
                                        answer.PointsEarned.toString()
                                    } else {
                                        ""
                                    }
                                )
                            }

                            val points = pointsText
                                .replace(',', '.')
                                .toDoubleOrNull()

                            val validGrade = points != null &&
                                    points.isFinite() &&
                                    points >= 0.0 &&
                                    points <= answer.MaxPoints &&
                                    points * 100 == kotlin.math.round(points * 100)

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(
                                    containerColor = colorScheme.surface,
                                    contentColor = colorScheme.onSurface
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 2.dp
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {

                                    Text(
                                        text = stringResource(R.string.question),
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = answer.QuestionText,
                                        color = colorScheme.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = stringResource(R.string.student_answer),
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = answer.TextAnswer,
                                        color = colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = stringResource(
                                            R.string.maximum_points,
                                            answer.MaxPoints
                                        ),
                                        color = colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    if (answer.IsGraded) {
                                        Text(
                                            text = stringResource(
                                                R.string.graded_score,
                                                answer.PointsEarned,
                                                answer.MaxPoints
                                            ),
                                            color = colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    OutlinedTextField(
                                        value = pointsText,
                                        onValueChange = { newValue ->
                                            val normalized = newValue.replace(',', '.')

                                            val validFormat =
                                                normalized.count { it == '.' } <= 1 &&
                                                        normalized.all {
                                                            it.isDigit() || it == '.'
                                                        } &&
                                                        (!normalized.contains('.') ||
                                                                normalized.substringAfter('.').length <= 2)

                                            if (validFormat) {
                                                pointsText = normalized
                                            }
                                        },
                                        label = {
                                            Text(stringResource(R.string.points_earned))
                                        },
                                        enabled = !answer.IsGraded && !isSaving,
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = colorScheme.onSurface,
                                            unfocusedTextColor = colorScheme.onSurface,
                                            focusedBorderColor = colorScheme.primary,
                                            unfocusedBorderColor = colorScheme.outline,
                                            focusedLabelColor = colorScheme.primary,
                                            unfocusedLabelColor = colorScheme.onSurfaceVariant,
                                            cursorColor = colorScheme.primary,
                                            focusedContainerColor = colorScheme.surface,
                                            unfocusedContainerColor = colorScheme.surface,
                                            disabledContainerColor = colorScheme.surfaceVariant.copy(
                                                alpha = 0.35f
                                            ),
                                            disabledTextColor = colorScheme.onSurfaceVariant,
                                            disabledBorderColor = colorScheme.outlineVariant,
                                            disabledLabelColor = colorScheme.onSurfaceVariant
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    if (!answer.IsGraded) {
                                        Button(
                                            onClick = {
                                                if (validGrade && points != null) {
                                                    onGrade(answer, points)
                                                }
                                            },
                                            enabled = !isSaving && validGrade,
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = MaterialTheme.shapes.medium,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = colorScheme.primary,
                                                contentColor = colorScheme.onPrimary,
                                                disabledContainerColor = colorScheme.surfaceVariant,
                                                disabledContentColor = colorScheme.onSurfaceVariant
                                            )
                                        ) {
                                            Text(
                                                text = if (isSaving) {
                                                    stringResource(R.string.saving)
                                                } else {
                                                    stringResource(R.string.submit_grade)
                                                },
                                                fontWeight = FontWeight.SemiBold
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
    }
}
