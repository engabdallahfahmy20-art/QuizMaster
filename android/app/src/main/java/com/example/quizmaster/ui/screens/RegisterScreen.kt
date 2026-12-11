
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

private val RegisterNavy = Color(0xFF172554)
private val RegisterBlue = Color(0xFF4169E1)
private val RegisterMuted = Color(0xFF64748B)
private val RegisterBackground = Color(0xFFF5F7FF)

private val RegisterColorScheme = lightColorScheme(
    primary = RegisterBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5ECFF),
    onPrimaryContainer = RegisterNavy,
    secondary = RegisterBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8EEFF),
    onSecondaryContainer = RegisterNavy,
    background = RegisterBackground,
    onBackground = RegisterNavy,
    surface = Color.White,
    onSurface = RegisterNavy,
    surfaceVariant = Color(0xFFE8EEFF),
    onSurfaceVariant = RegisterMuted,
    outline = Color(0xFFD9E1F2),
    error = Color(0xFFB91C1C),
    onError = Color.White
)

@Composable
fun RegisterScreen(
    onRegisterClick: (
        String, String, String, String, String,
        String, String, String, String
    ) -> Unit,
    onLoginClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var age by remember { mutableStateOf("") }
    var academicYear by remember { mutableStateOf("") }
    var college by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var specialization by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = RegisterColorScheme,
        typography = Typography()
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = RegisterBackground,
            contentColor = RegisterNavy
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
                        color = Color.White,
                        contentColor = RegisterNavy,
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
                                tint = RegisterNavy
                            )
                            Text(
                                text = "Back",
                                color = RegisterNavy,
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
                                colors = listOf(RegisterNavy, RegisterBlue)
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
                    text = "Create Student Account",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = RegisterNavy
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Join QuizMaster and complete your profile",
                    color = RegisterMuted,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Account Information
                RegisterSectionTitle(
                    title = "Account Information",
                    navy = RegisterNavy
                )

                Spacer(modifier = Modifier.height(14.dp))

                RegisterTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = "Full Name",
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
                    onValueChange = { email = it },
                    label = "Email Address",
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
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Password (minimum 8 characters)")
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
                                tint = RegisterMuted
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
                    title = "Student Information",
                    navy = RegisterNavy
                )

                Spacer(modifier = Modifier.height(14.dp))

                RegisterTextField(
                    value = age,
                    onValueChange = {
                        age = it.filter(Char::isDigit)
                    },
                    label = "Age",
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
                    onValueChange = { academicYear = it },
                    label = "Academic Year (e.g. First Year)",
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
                    onValueChange = { college = it },
                    label = "College",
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
                    onValueChange = { department = it },
                    label = "Department",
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
                    onValueChange = { specialization = it },
                    label = "Specialization",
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
                        phoneNumber = it.filter(Char::isDigit)
                    },
                    label = "Phone Number",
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
                        onRegisterClick(
                            fullName.trim(),
                            email.trim(),
                            password,
                            age,
                            academicYear.trim(),
                            college.trim(),
                            department.trim(),
                            specialization.trim(),
                            phoneNumber.trim()
                        )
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
                        text = "Create Account",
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
                        text = "Already have an account?",
                        color = RegisterMuted,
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
                            text = "Login",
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
        focusedTextColor = RegisterNavy,
        unfocusedTextColor = RegisterNavy,
        disabledTextColor = RegisterMuted,
        focusedBorderColor = RegisterBlue,
        unfocusedBorderColor = Color(0xFFD9E1F2),
        focusedLabelColor = RegisterBlue,
        unfocusedLabelColor = RegisterMuted,
        disabledLabelColor = RegisterMuted,
        cursorColor = RegisterBlue,
        focusedLeadingIconColor = RegisterBlue,
        unfocusedLeadingIconColor = RegisterBlue,
        focusedTrailingIconColor = RegisterMuted,
        unfocusedTrailingIconColor = RegisterMuted,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        disabledContainerColor = Color(0xFFF5F7FF)
    )
