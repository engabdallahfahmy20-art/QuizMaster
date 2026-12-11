
package com.example.quizmaster.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.quizmaster.R
import com.example.quizmaster.data.remote.EssaySubmissionDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstructorEssaySubmissionsScreen(
    submissions: List<EssaySubmissionDto>,
    isLoading: Boolean,
    onSubmissionClick: (EssaySubmissionDto) -> Unit,
    onRefresh: () -> Unit,
    errorMessage: String,
    onBackClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.essay_submissions),
                        color = colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text(
                            stringResource(R.string.back),
                            color = colorScheme.primary
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onRefresh) {
                        Text(
                            stringResource(R.string.refresh),
                            color = colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surface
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

            Text(
                text = stringResource(R.string.students_submissions),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )

            if (errorMessage.isNotBlank()) {
                Text(
                    text = errorMessage,
                    color = colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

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

                submissions.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            stringResource(R.string.no_essay_submissions),
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(submissions) { submission ->

                            Card(
                                onClick = {
                                    onSubmissionClick(submission)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 3.dp
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = submission.StudentName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = submission.QuizTitle,
                                        color = colorScheme.onSurface
                                    )

                                    Text(
                                        text = stringResource(
                                            R.string.course_label,
                                            submission.CourseName
                                        ),
                                        color = colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = stringResource(
                                            R.string.submitted_label,
                                            submission.SubmittedAt
                                                ?: stringResource(R.string.unknown)
                                        ),
                                        color = colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = if (
                                            submission.GradingStatus == "Pending"
                                        ) {
                                            stringResource(
                                                R.string.pending_essays,
                                                submission.PendingEssays
                                            )
                                        } else {
                                            stringResource(R.string.graded)
                                        },
                                        color = if (
                                            submission.GradingStatus == "Pending"
                                        ) {
                                            colorScheme.error
                                        } else {
                                            colorScheme.primary
                                        },
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = stringResource(R.string.view_answers),
                                        color = colorScheme.primary,
                                        fontWeight = FontWeight.Bold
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
