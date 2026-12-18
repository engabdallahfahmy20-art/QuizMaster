
package com.example.quizmaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.R
import com.example.quizmaster.ui.theme.Typography
import com.example.quizmaster.ui.theme.LoginBlue

@Composable
fun LoginScreen(
    email: String,
    password: String,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }

    // Keep the app-selected light/dark palette; only retain the login brand accent.
    val loginColorScheme = MaterialTheme.colorScheme.copy(
        primary = LoginBlue,
        onPrimary = Color.White,
        secondary = LoginBlue,
        onSecondary = Color.White
    )

    MaterialTheme(
        colorScheme = loginColorScheme,
        typography = Typography
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = loginColorScheme.background,
            contentColor = loginColorScheme.onBackground
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onBackClick,
                            shape = RoundedCornerShape(12.dp),
                            color = loginColorScheme.surface,
                            contentColor = loginColorScheme.onBackground,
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
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    tint = loginColorScheme.onBackground
                                )

                                Text(
                                    text = stringResource(R.string.back),
                                    color = loginColorScheme.onBackground,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF172554), LoginBlue)
                                ),
                                shape = RoundedCornerShape(24.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Q",
                            color = Color.White,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = stringResource(R.string.welcome_back),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = loginColorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(R.string.sign_in_subtitle),
                        color = loginColorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = onEmailChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text(stringResource(R.string.email_address))
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.MailOutline,
                                contentDescription = null,
                                tint = LoginBlue
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        ),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = loginColorScheme.onBackground,
                            unfocusedTextColor = loginColorScheme.onBackground,
                            disabledTextColor = loginColorScheme.onSurfaceVariant,
                            focusedBorderColor = LoginBlue,
                            unfocusedBorderColor = loginColorScheme.outline,
                            focusedLabelColor = LoginBlue,
                            unfocusedLabelColor = loginColorScheme.onSurfaceVariant,
                            cursorColor = LoginBlue,
                            focusedLeadingIconColor = LoginBlue,
                            unfocusedLeadingIconColor = LoginBlue,
                            focusedContainerColor = loginColorScheme.surface,
                            unfocusedContainerColor = loginColorScheme.surface
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = onPasswordChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text(stringResource(R.string.password))
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = LoginBlue
                            )
                        },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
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
                                    contentDescription = if (passwordVisible) {
                                        stringResource(R.string.hide)
                                    } else {
                                        stringResource(R.string.show)
                                    },
                                    tint = loginColorScheme.onSurfaceVariant
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = loginColorScheme.onBackground,
                            unfocusedTextColor = loginColorScheme.onBackground,
                            disabledTextColor = loginColorScheme.onSurfaceVariant,
                            focusedBorderColor = LoginBlue,
                            unfocusedBorderColor = loginColorScheme.outline,
                            focusedLabelColor = LoginBlue,
                            unfocusedLabelColor = loginColorScheme.onSurfaceVariant,
                            cursorColor = LoginBlue,
                            focusedLeadingIconColor = LoginBlue,
                            unfocusedLeadingIconColor = LoginBlue,
                            focusedTrailingIconColor = loginColorScheme.onSurfaceVariant,
                            unfocusedTrailingIconColor = loginColorScheme.onSurfaceVariant,
                            focusedContainerColor = loginColorScheme.surface,
                            unfocusedContainerColor = loginColorScheme.surface
                        )
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = {
                            onLoginClick()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        enabled = email.isNotBlank() && password.isNotBlank(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LoginBlue,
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
                            text = stringResource(R.string.login),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.dont_have_account),
                            color = loginColorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )

                        TextButton(
                            onClick = onRegisterClick
                        ) {
                            Text(
                                text = stringResource(R.string.register),
                                color = LoginBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
