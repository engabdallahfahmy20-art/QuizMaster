
package com.example.quizmaster.ui.screens

import androidx.compose.ui.res.stringResource

import com.example.quizmaster.R

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.data.remote.AdminCourseDetailsDto
import com.example.quizmaster.data.remote.AdminCourseDetailsResponse
import com.example.quizmaster.data.remote.AdminCourseStudentDto
import com.example.quizmaster.ui.theme.DetailsGreen
import com.example.quizmaster.ui.theme.DetailsRed

@Composable
fun AdminCourseDetailsScreen(
    details: AdminCourseDetailsResponse?,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onBackClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colorScheme.primary)
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = stringResource(R.string.admin_back),
                        tint = colorScheme.onPrimary
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.admin_course_details),
                        color = colorScheme.onPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        stringResource(R.string.admin_course_details_description),
                        color = colorScheme.onPrimary.copy(alpha = 0.75f),
                        fontSize = 11.sp
                    )
                }

                IconButton(
                    onClick = onRefresh,
                    enabled = !isLoading
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.admin_refresh),
                        tint = colorScheme.onPrimary
                    )
                }
            }
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 18.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isLoading) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape),
                        color = colorScheme.primary
                    )
                }
            }

            if (details == null && !isLoading) {
                item {
                    EmptyDetailsCard(
                        message = stringResource(R.string.admin_course_details_unavailable),
                        onRefresh = onRefresh
                    )
                }
            }

            details?.let { response ->

                item {
                    CourseSummaryCards(
                        course = response.course,
                        studentsCount = response.studentsCount
                    )
                }

                item {
                    CourseMainDetailsCard(
                        course = response.course,
                        studentsCount = response.studentsCount
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.admin_enrolled_students),
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                            Text(
                                stringResource(R.string.admin_students_enrolled_count, response.studentsCount),
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colorScheme.secondaryContainer
                        ) {
                            Text(
                                response.studentsCount.toString(),
                                modifier = Modifier.padding(
                                    horizontal = 13.dp,
                                    vertical = 7.dp
                                ),
                                color = colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (response.students.isEmpty()) {
                    item {
                        EmptyDetailsCard(
                            message = stringResource(R.string.admin_no_enrolled_students),
                            onRefresh = onRefresh
                        )
                    }
                } else {
                    items(
                        items = response.students,
                        key = { it.StudentId }
                    ) { student ->
                        EnrolledStudentCard(student = student)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun CourseSummaryCards(
    course: AdminCourseDetailsDto,
    studentsCount: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SummaryCard(
            modifier = Modifier.weight(1f),
            title = stringResource(R.string.admin_students),
            value = studentsCount.toString(),
            icon = Icons.Default.People,
            color = MaterialTheme.colorScheme.primary
        )

        SummaryCard(
            modifier = Modifier.weight(1f),
            title = stringResource(R.string.admin_course_id),
            value = stringResource(R.string.admin_course_number, course.CourseId),
            icon = Icons.Default.Tag,
            color = Color(0xFF9575CD)
        )

        SummaryCard(
            modifier = Modifier.weight(1f),
            title = stringResource(R.string.admin_status),
            value = if (course.IsActive) stringResource(R.string.admin_active) else stringResource(R.string.admin_inactive),
            icon = Icons.Default.CheckCircle,
            color = if (course.IsActive) DetailsGreen else DetailsRed
        )
    }
}

@Composable
private fun SummaryCard(
    modifier: Modifier,
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(22.dp)
            )
            Text(
                title,
                fontSize = 11.sp,
                color = colorScheme.onSurfaceVariant
            )
            Text(
                value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CourseMainDetailsCard(
    course: AdminCourseDetailsDto,
    studentsCount: Int
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Text(
                stringResource(R.string.admin_course_information),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Text(
                course.CourseName,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.primary
            )

            InfoRow(
                icon = Icons.Default.Tag,
                label = stringResource(R.string.admin_course_id),
                value = course.CourseId.toString()
            )

            InfoRow(
                icon = Icons.Default.Key,
                label = stringResource(R.string.admin_join_code),
                value = course.JoinCode
            )

            InfoRow(
                icon = Icons.Default.People,
                label = stringResource(R.string.admin_enrolled_students),
                value = studentsCount.toString()
            )

            HorizontalDivider(color = colorScheme.outlineVariant)

            Text(
                stringResource(R.string.admin_instructor_information),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            InfoRow(
                icon = Icons.Default.Person,
                label = stringResource(R.string.admin_instructor_name),
                value = course.InstructorName
            )

            InfoRow(
                icon = Icons.Default.Email,
                label = stringResource(R.string.admin_instructor_email),
                value = course.InstructorEmail
            )

            InfoRow(
                icon = Icons.Default.Badge,
                label = stringResource(R.string.admin_instructor_id_label),
                value = course.InstructorId.toString()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.admin_course_status),
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface
                )

                StatusChip(active = course.IsActive)
            }

            course.CreatedAt?.let {
                InfoRow(
                    icon = Icons.Default.School,
                    label = stringResource(R.string.admin_created_at),
                    value = it
                )
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = colorScheme.primary,
            modifier = Modifier.size(19.dp)
        )

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                label,
                fontSize = 11.sp,
                color = colorScheme.onSurfaceVariant
            )
            Text(
                value,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun EnrolledStudentCard(
    student: AdminCourseStudentDto
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .background(colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    student.FullName.firstOrNull()?.uppercase() ?: "S",
                    color = colorScheme.primary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    student.FullName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )

                Text(
                    student.Email,
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariant
                )

                Text(
                    stringResource(R.string.admin_student_id_value, student.StudentId),
                    fontSize = 11.sp,
                    color = colorScheme.primary
                )

                Text(
                    stringResource(R.string.admin_enrolled_date, student.EnrolledAt ?: stringResource(R.string.admin_unknown)),
                    fontSize = 11.sp,
                    color = colorScheme.onSurfaceVariant
                )
            }

            StatusChip(active = student.StudentIsActive)
        }
    }
}

@Composable
private fun StatusChip(active: Boolean) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        shape = RoundedCornerShape(50),
        color = if (active) {
            colorScheme.tertiaryContainer
        } else {
            colorScheme.errorContainer
        }
    ) {
        Text(
            text = if (active) stringResource(R.string.admin_active) else stringResource(R.string.admin_inactive),
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 6.dp
            ),
            color = if (active) {
                colorScheme.onTertiaryContainer
            } else {
                colorScheme.onErrorContainer
            },
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EmptyDetailsCard(
    message: String,
    onRefresh: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(25.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Default.School,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(38.dp)
            )

            Text(
                message,
                color = colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )

            Button(
                onClick = onRefresh,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary
                )
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = null
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.refresh))
            }
        }
    }
}
