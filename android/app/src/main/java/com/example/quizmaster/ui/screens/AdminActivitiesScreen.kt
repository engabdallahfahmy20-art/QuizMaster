
package com.example.quizmaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.data.remote.AdminActivityDto

private val ActivityBlue = Color(0xFF3159A8)
private val ActivityTeal = Color(0xFF0F766E)
private val ActivityPurple = Color(0xFF7C3AED)
private val ActivityOrange = Color(0xFFD97706)
private val ActivitySlate = Color(0xFF64748B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminActivitiesScreen(
    activities: List<AdminActivityDto>,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onAccountClick: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme

    var searchQuery by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("All") }

    val roles = remember(activities) {
        activities
            .map { it.ActorRole }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    val filteredActivities = remember(
        activities,
        searchQuery,
        selectedRole
    ) {
        activities.filter { activity ->
            val matchesSearch =
                searchQuery.isBlank() ||
                        activity.Description.contains(searchQuery, ignoreCase = true) ||
                        activity.ActorName.contains(searchQuery, ignoreCase = true) ||
                        activity.ActorRole.contains(searchQuery, ignoreCase = true) ||
                        activity.ActivityType.contains(searchQuery, ignoreCase = true)

            val matchesRole =
                selectedRole == "All" ||
                        activity.ActorRole.equals(selectedRole, ignoreCase = true)

            matchesSearch && matchesRole
        }
    }

    val uniqueActors = remember(activities) {
        activities.map { it.ActorUserId }.distinct().size
    }

    val activityTypesCount = remember(activities) {
        activities.map { it.ActivityType }.distinct().size
    }

    Scaffold(
        containerColor = colorScheme.background,

        topBar = {
            TopAppBar(
                title = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            "Activity Log",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )

                        Text(
                            "Monitor platform activity",
                            fontSize = 10.sp,
                            color = colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = colorScheme.primary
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
                tonalElevation = 5.dp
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
                    colors = activityNavigationColors()
                )

                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = "Notifications"
                        )
                    },
                    label = { Text("Notifications") },
                    colors = activityNavigationColors()
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onSettingsClick,
                    icon = {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    },
                    label = { Text("Settings") },
                    colors = activityNavigationColors()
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
                    colors = activityNavigationColors()
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {

            Spacer(Modifier.height(16.dp))

            // HEADER CARD

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.primary
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(19.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            "PLATFORM MONITORING",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.3.sp,
                            color = colorScheme.onPrimary.copy(alpha = 0.75f)
                        )

                        Text(
                            "Everything in one place.",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colorScheme.onPrimary
                        )

                        Text(
                            "Review the latest actions across QuizMaster.",
                            fontSize = 10.sp,
                            color = colorScheme.onPrimary.copy(alpha = 0.75f)
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    Surface(
                        modifier = Modifier.size(55.dp),
                        shape = RoundedCornerShape(17.dp),
                        color = colorScheme.onPrimary.copy(alpha = 0.13f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.History,
                                contentDescription = null,
                                tint = colorScheme.onPrimary.copy(alpha = 0.85f),
                                modifier = Modifier.size(29.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(17.dp))

            // SUMMARY

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ActivitySummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Total Activities",
                    value = activities.size.toString(),
                    icon = Icons.Default.History,
                    accent = ActivityBlue
                )

                ActivitySummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Unique Actors",
                    value = uniqueActors.toString(),
                    icon = Icons.Default.People,
                    accent = ActivityTeal
                )

                ActivitySummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Activity Types",
                    value = activityTypesCount.toString(),
                    icon = Icons.Default.Category,
                    accent = ActivityPurple
                )
            }

            Spacer(Modifier.height(19.dp))

            // SEARCH

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "Search activities, users...",
                        fontSize = 12.sp,
                        color = colorScheme.onSurface.copy(alpha = 0.55f)
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search",
                        tint = colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" }
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = colorScheme.onSurface
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(15.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = colorScheme.onSurface.copy(alpha = 0.2f),
                    focusedContainerColor = colorScheme.surface,
                    unfocusedContainerColor = colorScheme.surface,
                    focusedTextColor = colorScheme.onSurface,
                    unfocusedTextColor = colorScheme.onSurface,
                    cursorColor = colorScheme.primary
                )
            )

            Spacer(Modifier.height(15.dp))

            // ROLE FILTERS

            Text(
                "Filter by role",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Spacer(Modifier.height(9.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedRole == "All",
                    onClick = { selectedRole = "All" },
                    label = { Text("All") },
                    leadingIcon = if (selectedRole == "All") {
                        {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        null
                    },
                    colors = activityFilterColors()
                )

                roles.forEach { role ->
                    FilterChip(
                        selected = selectedRole == role,
                        onClick = { selectedRole = role },
                        label = { Text(role) },
                        leadingIcon = if (selectedRole == role) {
                            {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else {
                            null
                        },
                        colors = activityFilterColors()
                    )
                }
            }

            Spacer(Modifier.height(17.dp))

            // ACTIVITY LIST HEADER

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        "All Activities",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )

                    Text(
                        "${filteredActivities.size} activities found",
                        fontSize = 10.sp,
                        color = colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = colorScheme.primary.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 9.dp,
                            vertical = 6.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )

                        Text(
                            if (selectedRole == "All") "All roles" else selectedRole,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary
                        )
                    }
                }
            }

            Spacer(Modifier.height(11.dp))

            // ACTIVITY ITEMS

            if (filteredActivities.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(65.dp),
                            shape = CircleShape,
                            color = colorScheme.primary.copy(alpha = 0.12f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.SearchOff,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Text(
                            "No activities found",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )

                        Text(
                            "Try changing your search or filter.",
                            fontSize = 11.sp,
                            color = colorScheme.onSurface.copy(alpha = 0.65f)
                        )

                        TextButton(
                            onClick = {
                                searchQuery = ""
                                selectedRole = "All"
                            }
                        ) {
                            Text(
                                "Clear filters",
                                color = colorScheme.primary
                            )
                        }
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    filteredActivities.forEach { activity ->
                        ActivityItemCard(activity = activity)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

// ================= ACTIVITY CARD =================

@Composable
private fun ActivityItemCard(
    activity: AdminActivityDto
) {
    val colorScheme = MaterialTheme.colorScheme

    val (icon, accent, iconBackground) = activityStyle(
        activity.ActivityType
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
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
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                modifier = Modifier.size(43.dp),
                shape = RoundedCornerShape(13.dp),
                color = iconBackground
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    activity.Description,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.size(13.dp)
                    )

                    Text(
                        activity.ActorName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface.copy(alpha = 0.65f)
                    )

                    Text(
                        "•",
                        fontSize = 10.sp,
                        color = colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Text(
                        activity.ActorRole,
                        fontSize = 10.sp,
                        color = colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = iconBackground
                    ) {
                        Text(
                            activity.ActivityType.ifBlank { "Activity" },
                            modifier = Modifier.padding(
                                horizontal = 8.dp,
                                vertical = 5.dp
                            ),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            tint = colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.size(12.dp)
                        )

                        Text(
                            activity.CreatedAt,
                            fontSize = 9.sp,
                            color = colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                    }
                }
            }
        }
    }
}

// ================= SUMMARY CARD =================

@Composable
private fun ActivitySummaryCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = modifier.height(105.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(11.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(19.dp)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    value,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onSurface
                )

                Text(
                    title,
                    fontSize = 9.sp,
                    color = colorScheme.onSurface.copy(alpha = 0.65f),
                    maxLines = 1
                )
            }
        }
    }
}

// ================= ACTIVITY STYLE =================

private fun activityStyle(
    type: String
): Triple<ImageVector, Color, Color> {
    val normalized = type.lowercase()

    return when {
        normalized.contains("student") -> Triple(
            Icons.Default.School,
            ActivityBlue,
            ActivityBlue.copy(alpha = 0.13f)
        )

        normalized.contains("instructor") ||
                normalized.contains("teacher") -> Triple(
            Icons.Default.Person,
            ActivityTeal,
            ActivityTeal.copy(alpha = 0.13f)
        )

        normalized.contains("course") -> Triple(
            Icons.Default.MenuBook,
            ActivityPurple,
            ActivityPurple.copy(alpha = 0.13f)
        )

        normalized.contains("quiz") -> Triple(
            Icons.Default.Quiz,
            ActivityOrange,
            ActivityOrange.copy(alpha = 0.13f)
        )

        normalized.contains("setting") -> Triple(
            Icons.Default.Settings,
            ActivitySlate,
            ActivitySlate.copy(alpha = 0.13f)
        )

        else -> Triple(
            Icons.Default.Assessment,
            ActivityBlue,
            ActivityBlue.copy(alpha = 0.13f)
        )
    }
}

// ================= NAVIGATION COLORS =================

@Composable
private fun activityNavigationColors() =
    NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    )

// ================= FILTER COLORS =================

@Composable
private fun activityFilterColors() =
    FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.13f),
        selectedLabelColor = MaterialTheme.colorScheme.primary,
        selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
        containerColor = MaterialTheme.colorScheme.surface,
        labelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
        iconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
    )
