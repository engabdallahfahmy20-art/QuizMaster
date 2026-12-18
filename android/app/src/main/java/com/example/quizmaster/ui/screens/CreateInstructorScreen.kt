
package com.example.quizmaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.quizmaster.R
import com.example.quizmaster.ui.theme.CreateInstructorBlue
import com.example.quizmaster.ui.theme.CreateInstructorNavy

@Composable
fun CreateInstructorScreen(
    isLoading: Boolean,
    message: String,
    fullName: String,
    email: String,
    password: String,
    college: String,
    department: String,
    specialization: String,
    academicDegree: String,
    phoneNumber: String,
    onFieldChange: (String, String) -> Unit,
    onCreateInstructor: (
        String, String, String, String, String, String, String, String
    ) -> Unit,
    onBackClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CreateInstructorNavy)
                .padding(horizontal = 12.dp, vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = stringResource(R.string.create_instructor_back),
                    tint = Color.White
                )
            }

            Column(modifier = Modifier.padding(start = 4.dp)) {
                Text(
                    stringResource(R.string.create_instructor_title),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    stringResource(R.string.create_instructor_subtitle),
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 12.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Intro card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CreateInstructorBlue
                )
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(15.dp),
                        color = Color.White.copy(alpha = 0.15f),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(29.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(14.dp))

                    Column {
                        Text(
                            stringResource(R.string.create_instructor_new_heading),
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            stringResource(R.string.create_instructor_intro),
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Personal information
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionTitle(
                        title = stringResource(R.string.create_instructor_account_info),
                        subtitle = stringResource(R.string.create_instructor_basic_login),
                        icon = Icons.Default.Badge
                    )

                    InstructorInput(
                        label = stringResource(R.string.create_instructor_full_name),
                        value = fullName,
                        onValueChange = { onFieldChange("fullName", it) },
                        icon = Icons.Default.Person
                    )

                    InstructorInput(
                        label = stringResource(R.string.create_instructor_email),
                        value = email,
                        onValueChange = { onFieldChange("email", it) },
                        icon = Icons.Default.Email,
                        keyboardType = KeyboardType.Email
                    )

                    InstructorInput(
                        label = stringResource(R.string.create_instructor_password),
                        value = password,
                        onValueChange = { onFieldChange("password", it) },
                        icon = Icons.Default.Lock,
                        keyboardType = KeyboardType.Password,
                        isPassword = true
                    )
                }
            }

            // Academic information
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionTitle(
                        title = stringResource(R.string.create_instructor_academic_info),
                        subtitle = stringResource(R.string.create_instructor_academic_details),
                        icon = Icons.Default.School
                    )

                    InstructorInput(
                        label = stringResource(R.string.create_instructor_college),
                        value = college,
                        onValueChange = { onFieldChange("college", it) },
                        icon = Icons.Default.School
                    )

                    InstructorInput(
                        label = stringResource(R.string.create_instructor_department),
                        value = department,
                        onValueChange = { onFieldChange("department", it) },
                        icon = Icons.Default.Business
                    )

                    InstructorInput(
                        label = stringResource(R.string.create_instructor_specialization),
                        value = specialization,
                        onValueChange = { onFieldChange("specialization", it) },
                        icon = Icons.Default.WorkspacePremium
                    )

                    InstructorInput(
                        label = stringResource(R.string.create_instructor_degree),
                        value = academicDegree,
                        onValueChange = { onFieldChange("academicDegree", it) },
                        icon = Icons.Default.Badge
                    )

                    InstructorInput(
                        label = stringResource(R.string.create_instructor_phone),
                        value = phoneNumber,
                        onValueChange = { onFieldChange("phoneNumber", it) },
                        icon = Icons.Default.Phone,
                        keyboardType = KeyboardType.Phone
                    )
                }
            }

            // Message
            if (message.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(13.dp),
                    color = colorScheme.errorContainer
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.padding(14.dp),
                        color = colorScheme.onErrorContainer,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Create button
            Button(
                onClick = {
                    onCreateInstructor(
                        fullName.trim(),
                        email.trim(),
                        password,
                        college.trim(),
                        department.trim(),
                        specialization.trim(),
                        academicDegree.trim(),
                        phoneNumber.trim()
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                enabled = !isLoading &&
                        fullName.isNotBlank() &&
                        email.isNotBlank() &&
                        password.isNotBlank(),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                    disabledContainerColor = colorScheme.surfaceVariant,
                    disabledContentColor = colorScheme.onSurfaceVariant
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(23.dp),
                        color = colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(
                        stringResource(R.string.create_instructor_title),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String,
    icon: ImageVector
) {
    val colorScheme = MaterialTheme.colorScheme

    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colorScheme.primaryContainer,
                modifier = Modifier.size(43.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column {
                Text(
                    title,
                    color = colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    subtitle,
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        }

        HorizontalDivider(
            color = colorScheme.outlineVariant,
            modifier = Modifier.padding(top = 3.dp)
        )
    }
}

@Composable
private fun InstructorInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    val colorScheme = MaterialTheme.colorScheme

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        leadingIcon = {
            Icon(
                icon,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant
            )
        },
        visualTransformation = if (isPassword) {
            PasswordVisualTransformation()
        } else {
            androidx.compose.ui.text.input.VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        singleLine = true,
        shape = RoundedCornerShape(13.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colorScheme.onSurface,
            unfocusedTextColor = colorScheme.onSurface,
            focusedBorderColor = colorScheme.primary,
            unfocusedBorderColor = colorScheme.outline,
            focusedLabelColor = colorScheme.primary,
            unfocusedLabelColor = colorScheme.onSurfaceVariant,
            focusedLeadingIconColor = colorScheme.primary,
            unfocusedLeadingIconColor = colorScheme.onSurfaceVariant,
            cursorColor = colorScheme.primary,
            focusedContainerColor = colorScheme.surface,
            unfocusedContainerColor = colorScheme.surface
        )
    )
}
