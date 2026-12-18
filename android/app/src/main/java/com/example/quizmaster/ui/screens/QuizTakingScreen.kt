
package com.example.quizmaster.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.activity.compose.BackHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.quizmaster.R

import com.example.quizmaster.viewmodel.QuizAttemptUiState

@Composable
fun QuizTakingScreen(
    quizTitle: String,
    state: QuizAttemptUiState,
    onSelectOption: (Int, Int) -> Unit,
    onTextAnswerChange: (Int, String) -> Unit,
    onQuestionChange: (Int) -> Unit,
    onSubmit: () -> Unit,
    onBackClick: () -> Unit
) {
    BackHandler(enabled = true) { }
    val questions = state.questions
    val currentQuestion = state.currentQuestionIndex
    val answers = state.answers
    val textAnswers = state.textAnswers
    val remainingSeconds = state.remainingSeconds
    val isLoading = state.isLoading
    val isSubmitting = state.isSubmitting

    val colorScheme = MaterialTheme.colorScheme

    val primaryColor = colorScheme.primary
    val navy = colorScheme.onSurface
    val backgroundColor = colorScheme.background
    val mutedColor = colorScheme.onSurfaceVariant

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timerText = "%02d:%02d".format(minutes, seconds)
    val timerWarning = remainingSeconds <= 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {

        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(primaryColor)
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = quizTitle,
                    color = colorScheme.onPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = stringResource(R.string.quiz_in_progress),
                    color = colorScheme.onPrimary.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
        }

        if (questions.isNotEmpty() && !isLoading) {
            // Progress and Timer
            Column(
                modifier = Modifier.padding(
                    horizontal = 20.dp,
                    vertical = 18.dp
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(
                                R.string.question_progress,
                                currentQuestion + 1,
                                questions.size
                            ),
                            fontWeight = FontWeight.Bold,
                            color = navy,
                            fontSize = 15.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = stringResource(
                                R.string.question_label,
                                currentQuestion + 1
                            ),
                            color = mutedColor,
                            fontSize = 12.sp
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (timerWarning) {
                            colorScheme.errorContainer
                        } else {
                            colorScheme.primaryContainer
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 13.dp,
                                vertical = 9.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = if (timerWarning) {
                                    colorScheme.error
                                } else {
                                    colorScheme.primary
                                },
                                modifier = Modifier.size(18.dp)
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            Text(
                                text = timerText,
                                color = if (timerWarning) {
                                    colorScheme.onErrorContainer
                                } else {
                                    colorScheme.onPrimaryContainer
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                LinearProgressIndicator(
                    progress = {
                        (currentQuestion + 1).toFloat() / questions.size
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = primaryColor,
                    trackColor = colorScheme.surfaceVariant
                )
            }
        }

        // Question Area
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = primaryColor)
                }
            }

            questions.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        stringResource(R.string.no_questions_available),
                        color = mutedColor
                    )
                }
            }

            else -> {
                val question = questions[currentQuestion]

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.question_label,
                                        currentQuestion + 1
                                    ),
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 7.dp
                                    ),
                                    color = colorScheme.onPrimaryContainer,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = question.questionText,
                                fontSize = 19.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = navy
                            )

                            Spacer(modifier = Modifier.height(22.dp))

                            if (question.questionType == "Essay") {
                                Text(
                                    text = stringResource(R.string.essay_answer),
                                    color = primaryColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = textAnswers[question.id] ?: "",
                                    onValueChange = { newText ->
                                        onTextAnswerChange(question.id, newText)
                                    },
                                    enabled = !isSubmitting && !isLoading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp),
                                    placeholder = {
                                        Text(
                                            stringResource(
                                                R.string.write_answer_here
                                            ),
                                            color = mutedColor
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = colorScheme.onSurface,
                                        unfocusedTextColor = colorScheme.onSurface,
                                        disabledTextColor = mutedColor,
                                        focusedBorderColor = primaryColor,
                                        unfocusedBorderColor = colorScheme.outline,
                                        disabledBorderColor = colorScheme.outlineVariant,
                                        focusedLabelColor = primaryColor,
                                        unfocusedLabelColor = mutedColor,
                                        cursorColor = primaryColor,
                                        focusedContainerColor = colorScheme.surface,
                                        unfocusedContainerColor = colorScheme.surface,
                                        disabledContainerColor = colorScheme.surfaceVariant
                                    )
                                )
                            } else {
                                question.options.forEach { option ->
                                    val selected =
                                        answers[question.id] == option.id

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 12.dp)
                                            .clickable(
                                                enabled = !isSubmitting && !isLoading
                                            ) {
                                                onSelectOption(question.id, option.id)
                                            },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (selected) {
                                                colorScheme.primaryContainer
                                            } else {
                                                colorScheme.surfaceVariant
                                            }
                                        ),
                                        border = if (selected) {
                                            BorderStroke(
                                                1.5.dp,
                                                primaryColor
                                            )
                                        } else {
                                            BorderStroke(
                                                1.dp,
                                                colorScheme.outlineVariant
                                            )
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = selected,
                                                onClick = {
                                                    onSelectOption(question.id, option.id)
                                                },
                                                enabled = !isSubmitting && !isLoading,
                                                colors = RadioButtonDefaults.colors(
                                                    selectedColor = primaryColor
                                                )
                                            )

                                            Spacer(
                                                modifier = Modifier.width(8.dp)
                                            )

                                            Text(
                                                text = option.text,
                                                color = if (selected) {
                                                    colorScheme.onPrimaryContainer
                                                } else {
                                                    colorScheme.onSurfaceVariant
                                                },
                                                fontSize = 15.sp,
                                                modifier = Modifier.weight(1f)
                                            )

                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = primaryColor,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Fixed Navigation Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colorScheme.surface)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            if (currentQuestion > 0) {
                                onQuestionChange(currentQuestion - 1)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        enabled = currentQuestion > 0 &&
                                !isSubmitting,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            colorScheme.outline
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = primaryColor,
                            disabledContentColor = mutedColor
                        )
                    ) {
                        Text(
                            stringResource(R.string.previous),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (currentQuestion < questions.lastIndex) {
                        Button(
                            onClick = {
                                onQuestionChange(currentQuestion + 1)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryColor,
                                contentColor = colorScheme.onPrimary
                            )
                        ) {
                            Text(
                                stringResource(R.string.next_question),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                onSubmit()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            enabled = !isSubmitting && (answers.isNotEmpty() ||
                                    textAnswers.values.any {
                                        it.isNotBlank()
                                    }),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.tertiary,
                                contentColor = colorScheme.onTertiary,
                                disabledContainerColor = colorScheme.surfaceVariant,
                                disabledContentColor = colorScheme.onSurfaceVariant
                            )
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            Text(
                                stringResource(R.string.submit_quiz),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
