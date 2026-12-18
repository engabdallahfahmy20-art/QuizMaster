
package com.example.quizmaster.ui.screens

import com.example.quizmaster.R

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    fullName: String,
    email: String,
    role: String,
    onBackClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onHomeClick: () -> Unit = {},
    onCoursesClick: () -> Unit = {},
    onResultsClick: () -> Unit = {},
    onQuizzesClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme

    val accountType = when (role.lowercase()) {
        "admin" -> stringResource(R.string.qm_role_administrator)
        "instructor" -> stringResource(R.string.qm_role_instructor)
        "student" -> stringResource(R.string.qm_role_student)
        else -> role
    }

    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.qm_my_account),
                        color = colorScheme.onSurface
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
            when (role.trim().lowercase()) {

                // ADMIN
                "admin" -> {
                    NavigationBar(
                        containerColor = colorScheme.surface,
                        contentColor = colorScheme.onSurface
                    ) {
                        NavigationBarItem(
                            selected = false,
                            onClick = onHomeClick,
                            icon = {
                                Icon(Icons.Default.Home, contentDescription = stringResource(R.string.home))
                            },
                            label = { Text(stringResource(R.string.home)) },
                            colors = accountNavigationColors()
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = onNotificationsClick,
                            icon = {
                                Icon(Icons.Default.Notifications, contentDescription = stringResource(R.string.notifications))
                            },
                            label = { Text(stringResource(R.string.notifications)) },
                            colors = accountNavigationColors()
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = onSettingsClick,
                            icon = {
                                Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings))
                            },
                            label = { Text(stringResource(R.string.settings)) },
                            colors = accountNavigationColors()
                        )

                        NavigationBarItem(
                            selected = true,
                            onClick = {},
                            icon = {
                                Icon(Icons.Default.AccountCircle, contentDescription = stringResource(R.string.account))
                            },
                            label = { Text(stringResource(R.string.account)) },
                            colors = accountNavigationColors()
                        )
                    }
                }

                // INSTRUCTOR
                "instructor" -> {
                    NavigationBar(
                        containerColor = colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        NavigationBarItem(
                            selected = false,
                            onClick = onHomeClick,
                            icon = { Text("⌂", fontSize = 22.sp) },
                            label = {
                                Text(stringResource(com.example.quizmaster.R.string.home))
                            },
                            colors = accountNavigationColors()
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = onCoursesClick,
                            icon = { Text("▤", fontSize = 22.sp) },
                            label = {
                                Text(stringResource(com.example.quizmaster.R.string.courses))
                            },
                            colors = accountNavigationColors()
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = onQuizzesClick,
                            icon = { Text("▣", fontSize = 22.sp) },
                            label = {
                                Text(stringResource(com.example.quizmaster.R.string.quizzes))
                            },
                            colors = accountNavigationColors()
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = onSettingsClick,
                            icon = { Text("⚙", fontSize = 22.sp) },
                            label = {
                                Text(stringResource(com.example.quizmaster.R.string.settings))
                            },
                            colors = accountNavigationColors()
                        )

                        NavigationBarItem(
                            selected = true,
                            onClick = {},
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
                            colors = accountNavigationColors()
                        )
                    }
                }

                // STUDENT
                else -> {
                    NavigationBar(
                        containerColor = colorScheme.surface,
                        tonalElevation = 6.dp
                    ) {
                        NavigationBarItem(
                            selected = false,
                            onClick = onHomeClick,
                            icon = { Text("⌂", fontSize = 23.sp) },
                            label = {
                                Text(stringResource(com.example.quizmaster.R.string.home))
                            },
                            colors = accountNavigationColors()
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = onCoursesClick,
                            icon = { Text("▤", fontSize = 21.sp) },
                            label = {
                                Text(stringResource(com.example.quizmaster.R.string.courses))
                            },
                            colors = accountNavigationColors()
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = onResultsClick,
                            icon = { Text("▥", fontSize = 21.sp) },
                            label = {
                                Text(stringResource(com.example.quizmaster.R.string.results))
                            },
                            colors = accountNavigationColors()
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = onSettingsClick,
                            icon = { Text("⚙", fontSize = 21.sp) },
                            label = {
                                Text(stringResource(com.example.quizmaster.R.string.settings))
                            },
                            colors = accountNavigationColors()
                        )

                        NavigationBarItem(
                            selected = true,
                            onClick = {},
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
                            colors = accountNavigationColors()
                        )
                    }
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(24.dp))

            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = null,
                modifier = Modifier.size(100.dp),
                tint = colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = fullName,
                style = MaterialTheme.typography.headlineSmall,
                color = colorScheme.onBackground
            )

            Text(
                text = accountType,
                style = MaterialTheme.typography.bodyLarge,
                color = colorScheme.primary
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            null,
                            tint = colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                stringResource(R.string.qm_full_name),
                                style = MaterialTheme.typography.labelMedium,
                                color = colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                            Text(
                                fullName,
                                color = colorScheme.onSurface
                            )
                        }
                    }

                    HorizontalDivider(
                        color = colorScheme.onSurface.copy(alpha = 0.12f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Email,
                            null,
                            tint = colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                stringResource(R.string.qm_email_address),
                                style = MaterialTheme.typography.labelMedium,
                                color = colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                            Text(
                                email,
                                color = colorScheme.onSurface
                            )
                        }
                    }

                    HorizontalDivider(
                        color = colorScheme.onSurface.copy(alpha = 0.12f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Badge,
                            null,
                            tint = colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                stringResource(R.string.qm_account_type),
                                style = MaterialTheme.typography.labelMedium,
                                color = colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                            Text(
                                accountType,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    showLogoutDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.error
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Logout, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.logout))
            }

            if (showLogoutDialog) {
                AlertDialog(
                    onDismissRequest = {
                        showLogoutDialog = false
                    },
                    title = {
                        Text(stringResource(R.string.confirm_logout))
                    },
                    text = {
                        Text(stringResource(R.string.logout_confirmation))
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showLogoutDialog = false
                                onLogoutClick()
                            }
                        ) {
                            Text(stringResource(R.string.logout))
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showLogoutDialog = false
                            }
                        ) {
                            Text(stringResource(R.string.cancel))
                        }
                    },
                    containerColor = colorScheme.surface,
                    titleContentColor = colorScheme.onSurface,
                    textContentColor = colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun accountNavigationColors() =
    NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
        unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    )
