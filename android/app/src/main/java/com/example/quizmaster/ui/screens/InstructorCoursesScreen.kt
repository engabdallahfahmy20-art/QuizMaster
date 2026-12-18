package com.example.quizmaster.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.School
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
import com.example.quizmaster.data.remote.InstructorCourseDto
import com.example.quizmaster.ui.theme.CoursesBlue
import com.example.quizmaster.ui.theme.CoursesGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstructorCoursesScreen(
    courses: List<InstructorCourseDto>,
    isLoading: Boolean,
    onCreateCourse: () -> Unit,
    onCourseClick: (InstructorCourseDto) -> Unit,
    onCourseProgressClick: (InstructorCourseDto) -> Unit,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit = {},
    onCoursesClick: () -> Unit = {},
    onResultsClick: () -> Unit = {},
    onQuizzesClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onAccountClick: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.instructor_my_courses),
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                        fontSize = 19.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surface
                )
            )
        },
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
                    colors = instructorCoursesNavigationColors()
                )

                NavigationBarItem(
                    selected = true,
                    onClick = onCoursesClick,
                    icon = { Text("▤", fontSize = 21.sp) },
                    label = { Text(stringResource(R.string.courses)) },
                    colors = instructorCoursesNavigationColors()
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onQuizzesClick,
                    icon = { Text("▣", fontSize = 21.sp) },
                    label = { Text(stringResource(R.string.quizzes)) },
                    colors = instructorCoursesNavigationColors()
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onSettingsClick,
                    icon = { Text("⚙", fontSize = 21.sp) },
                    label = { Text(stringResource(R.string.settings)) },
                    colors = instructorCoursesNavigationColors()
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
                    colors = instructorCoursesNavigationColors()
                )
            }
        },
        containerColor = colorScheme.background
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                horizontal = 20.dp,
                vertical = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.your_classrooms),
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onBackground
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = stringResource(
                                R.string.courses_created,
                                courses.size
                            ),
                            fontSize = 13.sp,
                            color = colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = onCreateCourse,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoursesBlue
                        ),
                        shape = RoundedCornerShape(13.dp),
                        contentPadding = PaddingValues(
                            horizontal = 13.dp,
                            vertical = 11.dp
                        )
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )

                        Spacer(modifier = Modifier.width(5.dp))

                        Text(
                            text = stringResource(R.string.create),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            item {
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = colorScheme.primaryContainer
                        ) {
                            Box(
                                modifier = Modifier.size(45.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.School,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(13.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = stringResource(R.string.instructor_your_courses),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(3.dp))

                            Text(
                                text = stringResource(R.string.instructor_courses_subtitle),
                                fontSize = 11.sp,
                                color = colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = courses.size.toString(),
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary
                        )
                    }
                }
            }

            if (isLoading && courses.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = colorScheme.primary
                        )
                    }
                }
            } else {

                if (isLoading) {
                    item {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp),
                            color = colorScheme.primary
                        )
                    }
                }

                if (courses.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 25.dp),
                            shape = RoundedCornerShape(22.dp),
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
                                    .padding(27.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = colorScheme.primaryContainer
                                ) {
                                    Box(
                                        modifier = Modifier.size(75.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.School,
                                            contentDescription = null,
                                            tint = colorScheme.primary,
                                            modifier = Modifier.size(39.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                Text(
                                    text = stringResource(
                                        R.string.no_courses_yet
                                    ),
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = stringResource(
                                        R.string.create_first_course_description
                                    ),
                                    fontSize = 13.sp,
                                    color = colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                Button(
                                    onClick = onCreateCourse,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CoursesBlue
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = null
                                    )

                                    Spacer(modifier = Modifier.width(7.dp))

                                    Text(
                                        stringResource(
                                            R.string.create_your_first_course
                                        )
                                    )
                                }
                            }
                        }
                    }
                } else {

                    item {
                        Text(
                            text = stringResource(R.string.instructor_classrooms),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onBackground
                        )
                    }

                    items(
                        items = courses,
                        key = { it.CourseId }
                    ) { course ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCourseClick(course)
                                },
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
                                    .padding(18.dp)
                            ) {

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(13.dp),
                                        color = colorScheme.primaryContainer
                                    ) {
                                        Box(
                                            modifier = Modifier.size(48.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.School,
                                                contentDescription = null,
                                                tint = colorScheme.primary,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(13.dp))

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = course.CourseName,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onSurface
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = stringResource(R.string.classroom),
                                            fontSize = 11.sp,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Text(
                                        text = "›",
                                        fontSize = 27.sp,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(17.dp))

                                HorizontalDivider(
                                    color = colorScheme.outlineVariant
                                )

                                Spacer(modifier = Modifier.height(15.dp))

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(13.dp),
                                    color = colorScheme.surfaceVariant
                                ) {
                                    Row(
                                        modifier = Modifier.padding(13.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Key,
                                            contentDescription = null,
                                            tint = colorScheme.primary,
                                            modifier = Modifier.size(19.dp)
                                        )

                                        Spacer(modifier = Modifier.width(9.dp))

                                        Column(
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    R.string.join_code_label
                                                ),
                                                fontSize = 10.sp,
                                                color = colorScheme.onSurfaceVariant
                                            )

                                            Spacer(modifier = Modifier.height(3.dp))

                                            Text(
                                                text = course.JoinCode,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colorScheme.onSurface
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (course.IsActive) {
                                                CoursesGreen.copy(alpha = 0.12f)
                                            } else {
                                                colorScheme.errorContainer
                                            }
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    if (course.IsActive) R.string.active
                                                    else R.string.disabled
                                                ),
                                                modifier = Modifier.padding(
                                                    horizontal = 9.dp,
                                                    vertical = 6.dp
                                                ),
                                                color = CoursesGreen,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(15.dp))

                                Button(
                                    onClick = {
                                        onCourseProgressClick(course)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CoursesBlue
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(
                                        vertical = 12.dp
                                    )
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.student_progress
                                        ),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(modifier = Modifier.width(7.dp))

                                    Text("→")
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun instructorCoursesNavigationColors() =
    NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer
    )
