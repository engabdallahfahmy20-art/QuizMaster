
package com.example.quizmaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.quizmaster.model.Student
import com.example.quizmaster.R
import androidx.compose.ui.res.stringResource
import com.example.quizmaster.ui.theme.AdminStudentsGreen

@Composable
fun AdminStudentsScreen(
    students: List<Student>,
    isLoading: Boolean,
    message: String,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onToggleStudentStatus: (Int, Boolean) -> Unit,
    onBackClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val activeStudents = students.count { it.IsActive }
    val inactiveStudents = students.size - activeStudents

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colorScheme.primary)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.admin_back),
                            tint = colorScheme.onPrimary
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.admin_student_management),
                            style = MaterialTheme.typography.titleLarge,
                            color = colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = stringResource(R.string.admin_students_description),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onPrimary.copy(alpha = 0.72f)
                        )
                    }

                    IconButton(
                        onClick = onRefresh,
                        enabled = !isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.admin_refresh),
                            tint = colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 18.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StudentSummaryCard(
                        title = stringResource(R.string.admin_total),
                        value = students.size.toString(),
                        icon = Icons.Default.People,
                        modifier = Modifier.weight(1f),
                        iconColor = colorScheme.primary
                    )

                    StudentSummaryCard(
                        title = stringResource(R.string.admin_active),
                        value = activeStudents.toString(),
                        icon = Icons.Default.CheckCircle,
                        modifier = Modifier.weight(1f),
                        iconColor = AdminStudentsGreen
                    )

                    StudentSummaryCard(
                        title = stringResource(R.string.admin_inactive),
                        value = inactiveStudents.toString(),
                        icon = Icons.Default.Person,
                        modifier = Modifier.weight(1f),
                        iconColor = colorScheme.error
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(stringResource(R.string.search_students_hint))
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.admin_search),
                            tint = colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    onSearchChange("")
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = stringResource(R.string.admin_clear_search),
                                    tint = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = colorScheme.onSurface,
                        unfocusedTextColor = colorScheme.onSurface,
                        focusedBorderColor = colorScheme.primary,
                        unfocusedBorderColor = colorScheme.outline,
                        focusedContainerColor = colorScheme.surface,
                        unfocusedContainerColor = colorScheme.surface,
                        focusedLabelColor = colorScheme.primary,
                        unfocusedLabelColor = colorScheme.onSurfaceVariant,
                        cursorColor = colorScheme.primary
                    )
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.admin_all_students),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )

                        Text(
                            text = stringResource(R.string.admin_students_found_count, students.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colorScheme.primaryContainer
                    ) {
                        Text(
                            text = stringResource(R.string.admin_students),
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 7.dp
                            ),
                            color = colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (isLoading) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = colorScheme.primary
                    )
                }
            }

            if (message.isNotBlank()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = colorScheme.errorContainer
                    ) {
                        Text(
                            text = message,
                            modifier = Modifier.padding(14.dp),
                            color = colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            if (students.isEmpty()) {
                item {
                    if (isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 45.dp),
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
                                    text = stringResource(R.string.admin_loading_students),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        EmptyStudentsState(
                            hasSearch = searchQuery.isNotBlank()
                        )
                    }
                }
            } else {
                items(
                    items = students,
                    key = { it.UserId }
                ) { student ->
                    AdminStudentCard(
                        student = student,
                        onToggleStatus = { newStatus ->
                            onToggleStudentStatus(
                                student.UserId,
                                newStatus
                            )
                        }
                    )
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun StudentSummaryCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    iconColor: Color
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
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
                .padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(
                        color = colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AdminStudentCard(
    student: Student,
    onToggleStatus: (Boolean) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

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
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = colorScheme.primaryContainer,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = student.FullName
                            .trim()
                            .firstOrNull()
                            ?.uppercase() ?: "?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onPrimaryContainer
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = student.FullName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(3.dp))

                    Text(
                        text = student.Email,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.primary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                StudentStatusBadge(
                    isActive = student.IsActive
                )
            }

            Spacer(Modifier.height(16.dp))

            HorizontalDivider(
                color = colorScheme.outlineVariant
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.admin_student_information),
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            StudentInfoRow(
                label = stringResource(R.string.admin_student_id),
                value = student.UserId.toString()
            )

            StudentInfoRow(
                label = stringResource(R.string.admin_age),
                value = student.Age.toString()
            )

            StudentInfoRow(
                label = stringResource(R.string.admin_academic_year),
                value = student.AcademicYear
            )

            StudentInfoRow(
                label = stringResource(R.string.admin_college),
                value = student.College
            )

            StudentInfoRow(
                label = stringResource(R.string.admin_department),
                value = student.Department
            )

            StudentInfoRow(
                label = stringResource(R.string.admin_specialization),
                value = student.Specialization
            )

            StudentInfoRow(
                label = stringResource(R.string.admin_phone),
                value = student.PhoneNumber
            )

            Spacer(Modifier.height(14.dp))

            HorizontalDivider(
                color = colorScheme.outlineVariant
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (student.IsActive) {
                            stringResource(R.string.admin_account_active)
                        } else {
                            stringResource(R.string.admin_account_disabled)
                        },
                        color = if (student.IsActive) {
                            AdminStudentsGreen
                        } else {
                            colorScheme.error
                        },
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )

                    Spacer(Modifier.height(3.dp))

                    Text(
                        text = if (student.IsActive) {
                            stringResource(R.string.admin_student_access_enabled)
                        } else {
                            stringResource(R.string.admin_student_access_disabled)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = student.IsActive,
                    onCheckedChange = onToggleStatus,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colorScheme.onPrimary,
                        checkedTrackColor = AdminStudentsGreen,
                        uncheckedThumbColor = colorScheme.onPrimary,
                        uncheckedTrackColor = colorScheme.error
                    )
                )
            }
        }
    }
}

@Composable
private fun StudentStatusBadge(
    isActive: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme

    val badgeColor = if (isActive) {
        AdminStudentsGreen
    } else {
        colorScheme.error
    }

    val badgeBackground = if (isActive) {
        colorScheme.tertiaryContainer
    } else {
        colorScheme.errorContainer
    }

    val badgeTextColor = if (isActive) {
        colorScheme.onTertiaryContainer
    } else {
        colorScheme.onErrorContainer
    }

    Surface(
        shape = CircleShape,
        color = badgeBackground
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 9.dp,
                vertical = 6.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(
                        badgeColor,
                        CircleShape
                    )
            )

            Spacer(Modifier.width(5.dp))

            Text(
                text = if (isActive) stringResource(R.string.admin_active) else stringResource(R.string.admin_inactive),
                color = badgeTextColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StudentInfoRow(
    label: String,
    value: String
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(0.85f),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = colorScheme.onSurfaceVariant
        )

        Text(
            text = value.ifBlank { "—" },
            modifier = Modifier.weight(1.15f),
            style = MaterialTheme.typography.bodySmall,
            color = colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}

@Composable
private fun EmptyStudentsState(
    hasSearch: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 40.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = colorScheme.primary.copy(alpha = 0.65f),
                modifier = Modifier.size(48.dp)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = if (hasSearch) {
                    stringResource(R.string.admin_no_matching_students)
                } else {
                    stringResource(R.string.admin_no_students_found)
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = if (hasSearch) {
                    stringResource(R.string.admin_try_other_search)
                } else {
                    stringResource(R.string.admin_no_students_display)
                },
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}
