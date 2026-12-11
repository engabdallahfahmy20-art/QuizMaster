
package com.example.quizmaster.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    selectedTheme: String,
    selectedLanguage: String,
    userRole: String,
    onThemeChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onLogoutClick: () -> Unit,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit = {},
    onCoursesClick: () -> Unit = {},
    onResultsClick: () -> Unit = {},
    onQuizzesClick: () -> Unit = {},
    onStudentsClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onAccountClick: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme

    var showLogoutDialog by remember { mutableStateOf(false) }

    val role = userRole.trim().lowercase()

    Scaffold(
        containerColor = colorScheme.background,

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings),
                        color = colorScheme.onSurface,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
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
            when (role) {

                // =========================
                // ADMIN BOTTOM BAR
                // =========================
                "admin" -> {
                    NavigationBar(
                        containerColor = colorScheme.surface
                    ) {
                        NavigationBarItem(
                            selected = false,
                            onClick = onHomeClick,
                            icon = {
                                Icon(
                                    Icons.Default.Home,
                                    contentDescription = "Home"
                                )
                            },
                            label = { Text("Home") },
                            colors = settingsNavigationColors()
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = onNotificationsClick,
                            icon = {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = "Notifications"
                                )
                            },
                            label = { Text("Notifications") },
                            colors = settingsNavigationColors()
                        )

                        NavigationBarItem(
                            selected = true,
                            onClick = {},
                            icon = {
                                Icon(
                                    Icons.Default.Settings,
                                    contentDescription = "Settings"
                                )
                            },
                            label = { Text("Settings") },
                            colors = settingsNavigationColors()
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = onAccountClick,
                            icon = {
                                Icon(
                                    Icons.Default.AccountCircle,
                                    contentDescription = "Account"
                                )
                            },
                            label = { Text("Account") },
                            colors = settingsNavigationColors()
                        )
                    }
                }

                // =========================
                // INSTRUCTOR BOTTOM BAR
                // =========================
                "instructor" -> {
                    NavigationBar(
                        containerColor = colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        NavigationBarItem(
                            selected = false,
                            onClick = onHomeClick,
                            icon = {
                                Text("⌂", fontSize = 22.sp)
                            },
                            label = {
                                Text(stringResource(R.string.home))
                            },
                            colors = settingsNavigationColors()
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
                            colors = settingsNavigationColors()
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
                            colors = settingsNavigationColors()
                        )

                        NavigationBarItem(
                            selected = true,
                            onClick = {},
                            icon = {
                                Text("⚙", fontSize = 22.sp)
                            },
                            label = {
                                Text(stringResource(R.string.settings))
                            },
                            colors = settingsNavigationColors()
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = onAccountClick,
                            icon = {
                                Icon(
                                    Icons.Default.AccountCircle,
                                    contentDescription = "Account"
                                )
                            },
                            label = {
                                Text(
                                    text = "Account",
                                    modifier = Modifier.offset(y = 3.dp)
                                )
                            },
                            colors = settingsNavigationColors()
                        )
                    }
                }

                // =========================
                // STUDENT BOTTOM BAR
                // =========================
                else -> {
                    NavigationBar(
                        containerColor = colorScheme.surface,
                        tonalElevation = 6.dp
                    ) {
                        NavigationBarItem(
                            selected = false,
                            onClick = onHomeClick,
                            icon = {
                                Text("⌂", fontSize = 23.sp)
                            },
                            label = {
                                Text(stringResource(R.string.home))
                            },
                            colors = settingsNavigationColors()
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = onCoursesClick,
                            icon = {
                                Text("▤", fontSize = 21.sp)
                            },
                            label = {
                                Text(stringResource(R.string.courses))
                            },
                            colors = settingsNavigationColors()
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = onResultsClick,
                            icon = {
                                Text("▥", fontSize = 21.sp)
                            },
                            label = {
                                Text(stringResource(R.string.results))
                            },
                            colors = settingsNavigationColors()
                        )

                        NavigationBarItem(
                            selected = true,
                            onClick = {},
                            icon = {
                                Text("⚙", fontSize = 21.sp)
                            },
                            label = {
                                Text(stringResource(R.string.settings))
                            },
                            colors = settingsNavigationColors()
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = onAccountClick,
                            icon = {
                                Icon(
                                    Icons.Default.AccountCircle,
                                    contentDescription = "Account"
                                )
                            },
                            label = {
                                Text(
                                    text = "Account",
                                    modifier = Modifier.offset(y = 3.dp)
                                )
                            },
                            colors = settingsNavigationColors()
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "Personalize your experience",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colorScheme.onBackground
                )

                Text(
                    "Manage your app preferences and account settings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            }

            SettingsSectionTitle(
                title = stringResource(R.string.appearance),
                subtitle = "Customize how the app looks.",
                icon = Icons.Default.DarkMode
            )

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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        stringResource(R.string.theme),
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface
                    )

                    Text(
                        "Select your preferred appearance.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(
                        color = colorScheme.outlineVariant
                    )

                    val themeOptions = listOf(
                        "System Default" to R.string.system_default,
                        "Light" to R.string.light_mode,
                        "Dark" to R.string.dark_mode
                    )

                    themeOptions.forEach { (themeValue, labelResource) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onThemeChange(themeValue)
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedTheme == themeValue,
                                onClick = {
                                    onThemeChange(themeValue)
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = colorScheme.primary
                                )
                            )

                            Spacer(Modifier.width(12.dp))

                            Text(
                                stringResource(labelResource),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            SettingsSectionTitle(
                title = stringResource(R.string.language),
                subtitle = "Choose your preferred app language.",
                icon = Icons.Default.Language
            )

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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        stringResource(R.string.app_language),
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface
                    )

                    Text(
                        "Select the language you want to use.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(
                        color = colorScheme.outlineVariant
                    )

                    val languageOptions = listOf(
                        "English" to R.string.english,
                        "العربية" to R.string.arabic
                    )

                    languageOptions.forEach { (languageValue, labelResource) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLanguageChange(languageValue)
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedLanguage == languageValue,
                                onClick = {
                                    onLanguageChange(languageValue)
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = colorScheme.primary
                                )
                            )

                            Spacer(Modifier.width(12.dp))

                            Text(
                                stringResource(labelResource),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Account",
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onBackground
                )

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
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Logout,
                                contentDescription = null,
                                tint = colorScheme.error
                            )

                            Spacer(Modifier.width(12.dp))

                            Column {
                                Text(
                                    stringResource(R.string.logout),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colorScheme.onSurface
                                )

                                Text(
                                    "Sign out of your QuizMaster account.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = {
                                showLogoutDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.error
                            )
                        ) {
                            Icon(
                                Icons.Default.Logout,
                                contentDescription = null
                            )

                            Spacer(Modifier.width(8.dp))

                            Text(stringResource(R.string.logout))
                        }
                    }
                }
            }

            Text(
                text = "QuizMaster",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            icon = {
                Icon(
                    Icons.Default.Logout,
                    contentDescription = null,
                    tint = colorScheme.error
                )
            },
            title = {
                Text("Confirm Logout")
            },
            text = {
                Text("Are you sure you want to logout from your account?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutClick()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = colorScheme.error
                    )
                ) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = colorScheme.surface
        )
    }
}

@Composable
private fun settingsNavigationColors() =
    NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

@Composable
private fun SettingsSectionTitle(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colorScheme.primaryContainer,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorScheme.primary
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = colorScheme.onBackground
            )

            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}
