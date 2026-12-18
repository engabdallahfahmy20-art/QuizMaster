package com.example.quizmaster.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.quizmaster.R
import com.example.quizmaster.ui.theme.InstructorBlue
import com.example.quizmaster.ui.theme.InstructorGreen
import com.example.quizmaster.ui.theme.InstructorPurple
import com.example.quizmaster.ui.theme.InstructorOrange

@Composable
fun InstructorHomeScreen(
    instructorName: String = "",
    coursesCount: Int = 0,
    publishedQuizzesCount: Int = 0,
    onCoursesClick: () -> Unit = {},
    onQuizzesClick: () -> Unit = {},
    onCreateQuizClick: () -> Unit = {},
    onResultsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onAccountClick: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    val displayInstructorName = instructorName.ifBlank {
        stringResource(R.string.qm_role_instructor)
    }

    Scaffold(
        containerColor = colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = {
                        Text("⌂", fontSize = 22.sp)
                    },
                    label = {
                        Text(stringResource(R.string.home))
                    },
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
                    icon = {
                        Text("▤", fontSize = 22.sp)
                    },
                    label = {
                        Text(stringResource(R.string.courses))
                    },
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
                    onClick = onQuizzesClick,
                    icon = {
                        Text("▣", fontSize = 22.sp)
                    },
                    label = {
                        Text(stringResource(R.string.quizzes))
                    },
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
                    icon = {
                        Text("⚙", fontSize = 22.sp)
                    },
                    label = {
                        Text(stringResource(R.string.settings))
                    },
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
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(
                            R.string.hello_instructor,
                            displayInstructorName
                        ),
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = stringResource(
                            R.string.instructor_home_subtitle
                        ),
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
                        modifier = Modifier.size(52.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayInstructorName
                                .trim()
                                .take(1)
                                .uppercase()
                                .ifBlank { "I" },
                            color = colorScheme.onPrimaryContainer,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            // Main Dashboard Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = InstructorBlue
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp)
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.instructor_dashboard_label),
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 7.dp
                            ),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.manage_classroom),
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(
                            R.string.manage_classroom_description
                        ),
                        color = Color(0xFFE0E7FF),
                        fontSize = 13.sp,
                        lineHeight = 21.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onCoursesClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = InstructorBlue
                        ),
                        shape = RoundedCornerShape(13.dp),
                        contentPadding = PaddingValues(
                            horizontal = 20.dp,
                            vertical = 12.dp
                        )
                    ) {
                        Text(
                            text = stringResource(
                                R.string.manage_courses
                            ),
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text("→", fontSize = 17.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Classroom Overview
            Text(
                text = stringResource(R.string.your_classroom),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = stringResource(R.string.instructor_home_subtitle),
                fontSize = 12.sp,
                color = colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(15.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InstructorSummaryCard(
                    title = stringResource(R.string.my_courses),
                    value = coursesCount.toString(),
                    symbol = "▤",
                    accent = InstructorBlue,
                    modifier = Modifier.weight(1f)
                )

                InstructorSummaryCard(
                    title = stringResource(R.string.my_quizzes_title),
                    value = publishedQuizzesCount.toString(),
                    symbol = "▣",
                    accent = InstructorPurple,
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

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = stringResource(R.string.instructor_home_description),
                fontSize = 12.sp,
                color = colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(15.dp))

            InstructorActionCard(
                title = stringResource(R.string.create_course_title),
                description = stringResource(
                    R.string.create_course_description
                ),
                buttonText = stringResource(
                    R.string.create_course_button
                ),
                symbol = "+",
                accent = InstructorBlue,
                onClick = onCoursesClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            InstructorActionCard(
                title = stringResource(R.string.my_quizzes_title),
                description = stringResource(
                    R.string.my_quizzes_description
                ),
                buttonText = stringResource(R.string.go_to_quizzes),
                symbol = "▣",
                accent = InstructorPurple,
                onClick = onQuizzesClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            InstructorActionCard(
                title = stringResource(R.string.instructor_results),
                description = stringResource(
                    R.string.instructor_results_description
                ),
                buttonText = stringResource(R.string.view_results),
                symbol = "★",
                accent = InstructorOrange,
                onClick = onResultsClick
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun InstructorSummaryCard(
    title: String,
    value: String,
    symbol: String,
    accent: Color,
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
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(17.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.10f)
            ) {
                Box(
                    modifier = Modifier.size(39.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = symbol,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = value,
                fontSize = 28.sp,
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
private fun InstructorActionCard(
    title: String,
    description: String,
    buttonText: String,
    symbol: String,
    accent: Color,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.10f)
            ) {
                Box(
                    modifier = Modifier.size(46.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = symbol,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
            }

            Spacer(modifier = Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(5.dp))

                TextButton(
                    onClick = onClick,
                    contentPadding = PaddingValues(
                        horizontal = 0.dp,
                        vertical = 3.dp
                    )
                ) {
                    Text(
                        text = buttonText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )

                    Spacer(modifier = Modifier.width(5.dp))

                    Text(
                        text = "→",
                        color = accent
                    )
                }
            }
        }
    }
}
