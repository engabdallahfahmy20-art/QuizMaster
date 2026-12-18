
package com.example.quizmaster.ui.screens

import androidx.compose.ui.res.stringResource

import com.example.quizmaster.R
import com.example.quizmaster.ui.theme.Typography

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.ui.theme.RegisterBlue

@Composable
fun RegisterScreen(
    fullName: String,
    email: String,
    password: String,
    age: String,
    academicYear: String,
    college: String,
    department: String,
    specialization: String,
    phoneNumber: String,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onAcademicYearChange: (String) -> Unit,
    onCollegeChange: (String) -> Unit,
    onDepartmentChange: (String) -> Unit,
    onSpecializationChange: (String) -> Unit,
    onPhoneNumberChange: (String) -> Unit,
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }


    // Inherit the selected app theme instead of forcing a light-only registration theme.
    val registerColorScheme = MaterialTheme.colorScheme.copy(
        primary = RegisterBlue,
        onPrimary = Color.White,
        secondary = RegisterBlue,
        onSecondary = Color.White
    )

    MaterialTheme(
        colorScheme = registerColorScheme,
        typography = Typography
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = registerColorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Back Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onBackClick,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onBackground,
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 10.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = stringResource(R.string.back),
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Logo
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF172554), RegisterBlue)
                            ),
                            shape = RoundedCornerShape(22.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Q",
                        color = Color.White,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = stringResource(R.string.create_student_account),
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.join_quizmaster_complete_profile),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Account Information
                RegisterSectionTitle(
                    title = stringResource(R.string.account_information),
                    navy = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(14.dp))

                RegisterTextField(
                    value = fullName,
                    onValueChange = onFullNameChange,
                    label = stringResource(R.string.full_name),
                    icon = {
                        Icon(
                            Icons.Default.Badge,
                            contentDescription = null,
                            tint = RegisterBlue
                        )
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                RegisterTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = stringResource(R.string.email_address),
                    icon = {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = null,
                            tint = RegisterBlue
                        )
                    },
                    keyboardType = KeyboardType.Email
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(stringResource(R.string.password_minimum_hint))
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = RegisterBlue
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                passwordVisible = !passwordVisible
                            }
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Default.VisibilityOff
                                } else {
                                    Icons.Default.Visibility
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = registerFieldColors()
                )

                Spacer(modifier = Modifier.height(26.dp))

                // Student Information
                RegisterSectionTitle(
                    title = stringResource(R.string.student_information),
                    navy = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(14.dp))

                RegisterTextField(
                    value = age,
                    onValueChange = {
                        onAgeChange(it)
                    },
                    label = stringResource(R.string.age),
                    icon = {
                        Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = RegisterBlue
                        )
                    },
                    keyboardType = KeyboardType.Number
                )

                Spacer(modifier = Modifier.height(12.dp))

                RegisterTextField(
                    value = academicYear,
                    onValueChange = onAcademicYearChange,
                    label = stringResource(R.string.academic_year_hint),
                    icon = {
                        Icon(
                            Icons.Default.School,
                            contentDescription = null,
                            tint = RegisterBlue
                        )
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                RegisterTextField(
                    value = college,
                    onValueChange = onCollegeChange,
                    label = stringResource(R.string.college),
                    icon = {
                        Icon(
                            Icons.Default.Domain,
                            contentDescription = null,
                            tint = RegisterBlue
                        )
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                RegisterTextField(
                    value = department,
                    onValueChange = onDepartmentChange,
                    label = stringResource(R.string.department),
                    icon = {
                        Icon(
                            Icons.Default.Domain,
                            contentDescription = null,
                            tint = RegisterBlue
                        )
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                RegisterTextField(
                    value = specialization,
                    onValueChange = onSpecializationChange,
                    label = stringResource(R.string.specialization),
                    icon = {
                        Icon(
                            Icons.Default.School,
                            contentDescription = null,
                            tint = RegisterBlue
                        )
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                RegisterTextField(
                    value = phoneNumber,
                    onValueChange = {
                        onPhoneNumberChange(it)
                    },
                    label = stringResource(R.string.phone_number),
                    icon = {
                        Icon(
                            Icons.Default.Call,
                            contentDescription = null,
                            tint = RegisterBlue
                        )
                    },
                    keyboardType = KeyboardType.Phone
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Create Account Button
                Button(
                    onClick = {
                        onRegisterClick()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    enabled = fullName.isNotBlank() &&
                            email.isNotBlank() &&
                            password.length >= 8 &&
                            age.isNotBlank() &&
                            academicYear.isNotBlank() &&
                            college.isNotBlank() &&
                            department.isNotBlank() &&
                            specialization.isNotBlank() &&
                            phoneNumber.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RegisterBlue,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFB8C5E8),
                        disabledContentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 1.dp
                    )
                ) {
                    Text(
                        text = stringResource(R.string.create_account),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.already_have_account),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )

                    TextButton(
                        onClick = onLoginClick,
                        contentPadding = PaddingValues(
                            horizontal = 4.dp,
                            vertical = 0.dp
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.login),
                            color = RegisterBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun RegisterSectionTitle(
    title: String,
    navy: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(22.dp)
                .background(
                    color = RegisterBlue,
                    shape = RoundedCornerShape(4.dp)
                )
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = navy
        )
    }
}

@Composable
private fun RegisterTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: @Composable () -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(label)
        },
        leadingIcon = icon,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        shape = RoundedCornerShape(14.dp),
        colors = registerFieldColors()
    )
}

@Composable
private fun registerFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = MaterialTheme.colorScheme.onBackground,
        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
        disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedBorderColor = RegisterBlue,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedLabelColor = RegisterBlue,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = RegisterBlue,
        focusedLeadingIconColor = RegisterBlue,
        unfocusedLeadingIconColor = RegisterBlue,
        focusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
    )
