
package com.example.quizmaster.ui.screens
import com.example.quizmaster.model.StudentCourse
import com.example.quizmaster.model.AvailableCourse

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.R
import com.example.quizmaster.ui.theme.StudentBlue
import com.example.quizmaster.ui.theme.StudentHomeGreen
import com.example.quizmaster.ui.theme.StudentPurple
import com.example.quizmaster.ui.theme.StudentOrange

@Composable
fun StudentHomeScreen(
    studentName: String = "",
    onCoursesClick: () -> Unit = {},
    onQuizzesClick: () -> Unit = {},
    onResultsClick: () -> Unit = {},
    onProgressClick: () -> Unit = {},
    coursesCount: Int = 0,
    quizzesTakenCount: Int = 0,
    courses: List<StudentCourse> = emptyList(),
    onSettingsClick: () -> Unit = {},
    onAccountClick: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    val displayStudentName = studentName.ifBlank {
        stringResource(R.string.qm_role_student)
    }

    Scaffold(
        containerColor = colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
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
                    label = { Text(stringResource(R.string.courses)) }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onResultsClick,
                    icon = { Text("▥", fontSize = 21.sp) },
                    label = { Text(stringResource(R.string.results)) }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onSettingsClick,
                    icon = { Text("⚙", fontSize = 21.sp) },
                    label = { Text(stringResource(R.string.settings)) }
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
                    }
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(
                            R.string.hello_student,
                            displayStudentName
                        ),
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = stringResource(R.string.ready_to_learn),
                        fontSize = 13.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    modifier = Modifier.clickable(
                        onClick = onAccountClick
                    ),
                    shape = CircleShape,
                    color = colorScheme.primaryContainer
                ) {
                    Box(
                        modifier = Modifier.size(50.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayStudentName
                                .trim()
                                .takeIf { it.isNotEmpty() }
                                ?.take(1)
                                ?.uppercase() ?: "S",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            // Main Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = StudentBlue
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp)
                ) {
                    Text(
                        text = stringResource(R.string.student_learning_journey),
                        color = Color(0xFFDCE8FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.keep_progress),
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(R.string.practice_regularly),
                        color = Color(0xFFE0E9FF),
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = onQuizzesClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = StudentBlue
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.explore_quizzes),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(27.dp))

            // Learning Statistics
            Text(
                text = stringResource(R.string.student_your_learning),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    title = stringResource(R.string.my_courses),
                    value = coursesCount.toString(),
                    symbol = "▤",
                    accentColor = StudentBlue,
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = stringResource(R.string.quizzes_taken),
                    value = quizzesTakenCount.toString(),
                    symbol = "✓",
                    accentColor = StudentHomeGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(27.dp))

            // Quick Actions
            Text(
                text = stringResource(R.string.quick_actions),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    title = stringResource(R.string.my_progress),
                    description = stringResource(R.string.track_performance),
                    symbol = "↗",
                    accentColor = StudentBlue,
                    modifier = Modifier.weight(1f),
                    onClick = onProgressClick
                )

                QuickActionCard(
                    title = stringResource(R.string.explore_quizzes),
                    description = stringResource(R.string.test_knowledge),
                    symbol = "?",
                    accentColor = StudentPurple,
                    modifier = Modifier.weight(1f),
                    onClick = onQuizzesClick
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    title = stringResource(R.string.results),
                    description = stringResource(R.string.review_results),
                    symbol = "▥",
                    accentColor = StudentHomeGreen,
                    modifier = Modifier.weight(1f),
                    onClick = onResultsClick
                )

                QuickActionCard(
                    title = stringResource(R.string.settings),
                    description = stringResource(R.string.manage_settings),
                    symbol = "⚙",
                    accentColor = StudentOrange,
                    modifier = Modifier.weight(1f),
                    onClick = onSettingsClick
                )
            }

            Spacer(modifier = Modifier.height(27.dp))

            // My Courses Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.my_courses),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground
                )

                TextButton(onClick = onCoursesClick) {
                    Text(
                        text = stringResource(R.string.see_all),
                        color = colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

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
                        .padding(20.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.courses_count,
                            coursesCount
                        ),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(7.dp))

                    Text(
                        text = stringResource(
                            R.string.join_course_description
                        ),
                        fontSize = 13.sp,
                        color = colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    OutlinedButton(
                        onClick = onCoursesClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = colorScheme.primary
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.join_course),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Motivation Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 0.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = stringResource(R.string.daily_motivation),
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(R.string.daily_motivation_quote),
                        color = colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    symbol: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = modifier,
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
                .padding(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentColor.copy(alpha = 0.10f)
            ) {
                Box(
                    modifier = Modifier.size(38.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = symbol,
                        color = accentColor,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(13.dp))

            Text(
                text = value,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = title,
                fontSize = 12.sp,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    description: String,
    symbol: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = modifier
            .clickable(onClick = onClick),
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
                .padding(15.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentColor.copy(alpha = 0.10f)
            ) {
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = symbol,
                        color = accentColor,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                fontSize = 11.sp,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}
