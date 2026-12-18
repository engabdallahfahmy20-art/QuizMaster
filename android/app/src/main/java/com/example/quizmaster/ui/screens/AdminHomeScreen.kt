
package com.example.quizmaster.ui.screens

import androidx.compose.ui.res.stringResource

import com.example.quizmaster.R

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.model.Instructor
import com.example.quizmaster.data.remote.AdminDashboardStatsDto
import com.example.quizmaster.data.remote.AdminActivityDto
import kotlinx.coroutines.launch
import com.example.quizmaster.ui.theme.AdminPurple
import com.example.quizmaster.ui.theme.AdminTeal
import com.example.quizmaster.ui.theme.AdminOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(
    adminName: String,
    instructors: List<Instructor>,
    isLoading: Boolean,
    message: String,
    onLoadInstructors: () -> Unit,
    onAddInstructorClick: () -> Unit,
    onToggleInstructorStatus: (Int, Boolean) -> Unit,
    onSettingsClick: () -> Unit,
    onManageStudentsClick: () -> Unit,
    onManageCoursesClick: () -> Unit,
    dashboardStats: AdminDashboardStatsDto? = null,
    onLoadDashboard: () -> Unit = {},
    dashboardLoading: Boolean = false,
    dashboardMessage: String = "",
    recentActivities: List<AdminActivityDto> = emptyList(),
    onNotificationsClick: () -> Unit,
    onAccountClick: () -> Unit,
    onViewAllActivities: (() -> Unit)? = null,
    onReportsClick: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    var selectedSection by remember { mutableStateOf("Dashboard") }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        onLoadInstructors()
        onLoadDashboard()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = colorScheme.surface
            ) {
                Spacer(Modifier.height(30.dp))

                Row(
                    modifier = Modifier.padding(horizontal = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = colorScheme.primary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.School,
                                contentDescription = null,
                                tint = colorScheme.onPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            "QuizMaster",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colorScheme.onSurface
                        )
                        Text(
                            stringResource(R.string.admin_administration),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(25.dp))
                HorizontalDivider(color = colorScheme.outlineVariant)
                Spacer(Modifier.height(14.dp))

                Text(
                    stringResource(R.string.admin_main_menu),
                    modifier = Modifier.padding(
                        horizontal = 22.dp,
                        vertical = 8.dp
                    ),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = colorScheme.onSurfaceVariant
                )

                val menuItems = listOf(
                    "Dashboard",
                    "Instructor Management",
                    "Student Management",
                    "Course Management",
                    "Settings"
                )

                menuItems.forEach { item ->
                    val icon = when (item) {
                        "Dashboard" -> Icons.Default.Dashboard
                        "Instructor Management" -> Icons.Default.People
                        "Student Management" -> Icons.Default.Groups
                        "Course Management" -> Icons.Default.MenuBook
                        else -> Icons.Default.Settings
                    }

                    NavigationDrawerItem(
                        icon = {
                            Icon(icon, contentDescription = null)
                        },
                        label = {
                            Text(
                                when (item) {
                                    "Dashboard" -> stringResource(R.string.dashboard)
                                    "Instructor Management" -> stringResource(R.string.instructor_management)
                                    "Student Management" -> stringResource(R.string.student_management)
                                    "Course Management" -> stringResource(R.string.course_management)
                                    else -> stringResource(R.string.settings)
                                },
                                fontWeight = if (selectedSection == item) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Medium
                                },
                                fontSize = 13.sp
                            )
                        },
                        selected = selectedSection == item,
                        onClick = {
                            scope.launch { drawerState.close() }

                            when (item) {
                                "Dashboard" -> {
                                    selectedSection = item
                                    onLoadDashboard()
                                    onLoadInstructors()
                                }

                                "Instructor Management" -> {
                                    selectedSection = item
                                    onLoadInstructors()
                                }

                                "Student Management" -> onManageStudentsClick()
                                "Course Management" -> onManageCoursesClick()
                                "Settings" -> onSettingsClick()
                            }
                        },
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 3.dp
                        ),
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = colorScheme.secondaryContainer,
                            selectedTextColor = colorScheme.primary,
                            selectedIconColor = colorScheme.primary,
                            unselectedTextColor = colorScheme.onSurfaceVariant,
                            unselectedIconColor = colorScheme.onSurfaceVariant
                        )
                    )
                }

                Spacer(Modifier.weight(1f))
                HorizontalDivider(color = colorScheme.outlineVariant)

                Text(
                    stringResource(R.string.admin_brand_subtitle),
                    modifier = Modifier.padding(20.dp),
                    fontSize = 10.sp,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    ) {
        Scaffold(
            containerColor = colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                when (selectedSection) {
                                    "Dashboard" -> stringResource(R.string.dashboard)
                                    "Instructor Management" -> stringResource(R.string.instructor_management)
                                    else -> selectedSection
                                },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                            Text(
                                stringResource(R.string.admin_brand_subtitle),
                                fontSize = 10.sp,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch { drawerState.open() }
                            }
                        ) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = stringResource(R.string.open_menu),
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
                        selected = true,
                        onClick = {
                            selectedSection = "Dashboard"
                            onLoadDashboard()
                            onLoadInstructors()
                        },
                        icon = {
                            Icon(Icons.Default.Home, contentDescription = stringResource(R.string.home))
                        },
                        label = { Text(stringResource(R.string.home)) },
                        colors = adminNavigationColors()
                    )

                    NavigationBarItem(
                        selected = false,
                        onClick = onNotificationsClick,
                        icon = {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = stringResource(R.string.notifications)
                            )
                        },
                        label = { Text(stringResource(R.string.notifications)) },
                        colors = adminNavigationColors()
                    )

                    NavigationBarItem(
                        selected = false,
                        onClick = onSettingsClick,
                        icon = {
                            Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings))
                        },
                        label = { Text(stringResource(R.string.settings)) },
                        colors = adminNavigationColors()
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
                        label = { Text(stringResource(R.string.account)) },
                        colors = adminNavigationColors()
                    )
                }
            }
        ) { padding ->

            when (selectedSection) {

                // ================= DASHBOARD =================

                "Dashboard" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                            .padding(top = 18.dp, bottom = 26.dp),
                        verticalArrangement = Arrangement.spacedBy(21.dp)
                    ) {

                        // WELCOME CARD

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(25.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colorScheme.primary
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            stringResource(R.string.admin_brand_tag),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.5.sp,
                                            color = Color(0xFFBFDBFE)
                                        )

                                        Text(
                                            stringResource(R.string.admin_welcome_back),
                                            fontSize = 14.sp,
                                            color = colorScheme.onPrimary.copy(alpha = 0.75f)
                                        )

                                        Text(
                                            adminName,
                                            fontSize = 25.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = colorScheme.onPrimary
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(15.dp),
                                        color = colorScheme.onPrimary.copy(alpha = 0.12f),
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.Shield,
                                                contentDescription = null,
                                                tint = Color(0xFFBFDBFE),
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    color = colorScheme.onPrimary.copy(alpha = 0.15f)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            stringResource(R.string.admin_platform_success_rate),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                            color = Color(0xFFBFDBFE)
                                        )

                                        Text(
                                            dashboardStats?.let {
                                                formatSuccessRate(it.averageSuccessRate)
                                            } ?: "—",
                                            fontSize = 29.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = colorScheme.onPrimary
                                        )

                                        Text(
                                            stringResource(R.string.admin_overall_performance),
                                            fontSize = 10.sp,
                                            color = colorScheme.onPrimary.copy(alpha = 0.7f)
                                        )
                                    }

                                    SuccessRateRing(
                                        rate = dashboardStats?.averageSuccessRate
                                    )
                                }
                            }
                        }

                        // PLATFORM OVERVIEW

                        Column(
                            verticalArrangement = Arrangement.spacedBy(13.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SectionHeader(
                                    stringResource(R.string.admin_platform_overview),
                                    stringResource(R.string.admin_platform_glance)
                                )

                                Surface(
                                    onClick = {
                                        onLoadDashboard()
                                        onLoadInstructors()
                                    },
                                    shape = CircleShape,
                                    color = colorScheme.surface,
                                    border = BorderStroke(1.dp, colorScheme.outlineVariant)
                                ) {
                                    Box(
                                        modifier = Modifier.size(39.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Refresh,
                                            contentDescription = stringResource(R.string.refresh_statistics),
                                            tint = colorScheme.primary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                DashboardStatCard(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Default.Groups,
                                    title = stringResource(R.string.students),
                                    value = dashboardStats?.totalStudents?.toString() ?: "—",
                                    accent = colorScheme.primary
                                )

                                DashboardStatCard(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Default.Quiz,
                                    title = stringResource(R.string.quizzes),
                                    value = dashboardStats?.totalQuizzes?.toString() ?: "—",
                                    accent = AdminPurple
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                DashboardStatCard(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Default.People,
                                    title = stringResource(R.string.instructors),
                                    value = if (isLoading && instructors.isEmpty()) {
                                        "—"
                                    } else {
                                        instructors.size.toString()
                                    },
                                    accent = AdminTeal
                                )

                                DashboardStatCard(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Default.TrendingUp,
                                    title = stringResource(R.string.success_rate),
                                    value = dashboardStats?.let {
                                        formatSuccessRate(it.averageSuccessRate)
                                    } ?: "—",
                                    accent = AdminOrange
                                )
                            }

                            if (isLoading || dashboardStats == null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            color = colorScheme.primary,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(Modifier.width(8.dp))
                                    }

                                    Text(
                                        if (isLoading) {
                                            stringResource(R.string.admin_updating_statistics)
                                        } else {
                                            stringResource(R.string.admin_statistics_unavailable)
                                        },
                                        fontSize = 10.sp,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (dashboardLoading) {
                                CircularProgressIndicator()
                            }

                            if (dashboardMessage.isNotBlank()) {
                                Text(
                                    text = dashboardMessage,
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // REPORTS CENTER

                        Column(
                            verticalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            SectionHeader(
                                stringResource(R.string.admin_reports_analytics),
                                stringResource(R.string.admin_reports_description)
                            )

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onReportsClick),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(53.dp),
                                        shape = RoundedCornerShape(15.dp),
                                        color = colorScheme.secondaryContainer
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.Assessment,
                                                contentDescription = null,
                                                tint = colorScheme.primary,
                                                modifier = Modifier.size(27.dp)
                                            )
                                        }
                                    }

                                    Spacer(Modifier.width(13.dp))

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            stringResource(R.string.admin_reports_center),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onSurface
                                        )

                                        Text(
                                            stringResource(R.string.admin_reports_scope),
                                            fontSize = 10.sp,
                                            color = colorScheme.onSurfaceVariant
                                        )

                                        Text(
                                            stringResource(R.string.admin_excel_pdf_reports),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.primary
                                        )
                                    }

                                    Icon(
                                        Icons.Default.ArrowForward,
                                        contentDescription = stringResource(R.string.admin_open_reports),
                                        tint = colorScheme.primary
                                    )
                                }
                            }
                        }

                        // RECENT ACTIVITIES

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(13.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            stringResource(R.string.admin_recent_activities),
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onSurface
                                        )

                                        Text(
                                            stringResource(R.string.admin_latest_updates),
                                            fontSize = 10.sp,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(9.dp),
                                        color = colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            stringResource(R.string.admin_activities_count, recentActivities.size),
                                            modifier = Modifier.padding(
                                                horizontal = 9.dp,
                                                vertical = 6.dp
                                            ),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.primary
                                        )
                                    }
                                }

                                HorizontalDivider(color = colorScheme.outlineVariant)

                                if (recentActivities.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 22.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.History,
                                                contentDescription = null,
                                                tint = colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(28.dp)
                                            )

                                            Text(
                                                stringResource(R.string.admin_no_recent_activities),
                                                fontSize = 12.sp,
                                                color = colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                } else {
                                    recentActivities.take(4).forEachIndexed { index, activity ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Surface(
                                                modifier = Modifier.size(37.dp),
                                                shape = RoundedCornerShape(11.dp),
                                                color = colorScheme.secondaryContainer
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        Icons.Default.History,
                                                        contentDescription = null,
                                                        tint = colorScheme.primary,
                                                        modifier = Modifier.size(19.dp)
                                                    )
                                                }
                                            }

                                            Spacer(Modifier.width(11.dp))

                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    activity.Description,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = colorScheme.onSurface,
                                                    maxLines = 2
                                                )

                                                Text(
                                                    "${activity.ActorName} • ${activity.ActorRole}",
                                                    fontSize = 10.sp,
                                                    color = colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )

                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        Icons.Default.Schedule,
                                                        contentDescription = null,
                                                        tint = colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(12.dp)
                                                    )

                                                    Spacer(Modifier.width(4.dp))

                                                    Text(
                                                        activity.CreatedAt,
                                                        fontSize = 10.sp,
                                                        color = colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }

                                        if (index != recentActivities.take(4).lastIndex) {
                                            HorizontalDivider(
                                                color = colorScheme.outlineVariant,
                                                modifier = Modifier.padding(start = 48.dp)
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = colorScheme.outlineVariant)

                                TextButton(
                                    onClick = {
                                        onViewAllActivities?.invoke()
                                    },
                                    enabled = onViewAllActivities != null,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        stringResource(R.string.admin_view_all_activities),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.primary
                                    )

                                    Spacer(Modifier.width(5.dp))

                                    Icon(
                                        Icons.Default.ArrowForward,
                                        contentDescription = null,
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // ================= INSTRUCTOR MANAGEMENT =================

                "Instructor Management" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .background(colorScheme.background)
                            .padding(horizontal = 16.dp)
                            .padding(top = 16.dp)
                    ) {

                        // HEADER

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    stringResource(R.string.instructor_management),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )

                                Spacer(Modifier.height(4.dp))

                                Text(
                                    stringResource(R.string.admin_manage_instructors_description),
                                    fontSize = 12.sp,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colorScheme.surface,
                                border = BorderStroke(1.dp, colorScheme.outlineVariant)
                            ) {
                                IconButton(
                                    onClick = onLoadInstructors,
                                    enabled = !isLoading
                                ) {
                                    Icon(
                                        Icons.Default.Refresh,
                                        contentDescription = stringResource(R.string.refresh),
                                        tint = colorScheme.primary
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        // STATISTICS CARD

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier.size(46.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = colorScheme.secondaryContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.People,
                                            contentDescription = null,
                                            tint = colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.width(13.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        stringResource(R.string.admin_registered_instructors),
                                        fontSize = 12.sp,
                                        color = colorScheme.onSurfaceVariant
                                    )

                                    Spacer(Modifier.height(3.dp))

                                    Text(
                                        instructors.size.toString(),
                                        fontSize = 23.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onSurface
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        stringResource(R.string.instructors).uppercase(),
                                        modifier = Modifier.padding(
                                            horizontal = 9.dp,
                                            vertical = 7.dp
                                        ),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.primary
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // ADD INSTRUCTOR

                        Button(
                            onClick = onAddInstructorClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )

                            Spacer(Modifier.width(9.dp))

                            Text(
                                stringResource(R.string.admin_add_new_instructor),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // MESSAGE

                        if (message.isNotBlank()) {
                            Spacer(Modifier.height(12.dp))

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = colorScheme.errorContainer
                            ) {
                                Text(
                                    message,
                                    modifier = Modifier.padding(13.dp),
                                    color = colorScheme.onErrorContainer,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        // LIST HEADING

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(R.string.admin_all_instructors),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                stringResource(R.string.admin_accounts_count, instructors.size),
                                fontSize = 11.sp,
                                color = colorScheme.onSurfaceVariant
                            )
                        }

                        // INSTRUCTORS CONTENT

                        when {
                            isLoading -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CircularProgressIndicator(
                                            color = colorScheme.primary,
                                            strokeWidth = 3.dp
                                        )

                                        Spacer(Modifier.height(12.dp))

                                        Text(
                                            stringResource(R.string.admin_loading_instructors),
                                            color = colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            instructors.isEmpty() -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = colorScheme.surface
                                        ),
                                        border = BorderStroke(1.dp, colorScheme.outlineVariant)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(28.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(
                                                Icons.Default.People,
                                                contentDescription = null,
                                                tint = colorScheme.primary,
                                                modifier = Modifier.size(42.dp)
                                            )

                                            Spacer(Modifier.height(12.dp))

                                            Text(
                                                stringResource(R.string.admin_no_instructors_found),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colorScheme.onSurface
                                            )

                                            Spacer(Modifier.height(5.dp))

                                            Text(
                                                stringResource(R.string.admin_add_instructor_to_start),
                                                fontSize = 12.sp,
                                                color = colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            else -> {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(bottom = 20.dp)
                                ) {
                                    items(
                                        items = instructors,
                                        key = { it.UserId }
                                    ) { instructor ->

                                        InstructorManagementCard(
                                            instructor = instructor,
                                            onToggleStatus = onToggleInstructorStatus
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================= INSTRUCTOR CARD =================

@Composable
private fun InstructorManagementCard(
    instructor: Instructor,
    onToggleStatus: (Int, Boolean) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        ),
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(49.dp),
                    shape = RoundedCornerShape(15.dp),
                    color = colorScheme.secondaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            instructor.FullName
                                .trim()
                                .firstOrNull()
                                ?.uppercase() ?: "I",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        instructor.FullName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )

                    Text(
                        instructor.Email,
                        fontSize = 11.sp,
                        color = colorScheme.onSurfaceVariant
                    )

                    Text(
                        stringResource(R.string.admin_instructor_id, instructor.UserId),
                        fontSize = 10.sp,
                        color = colorScheme.primary
                    )
                }
            }

            HorizontalDivider(color = colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusChip(
                    text = if (instructor.IsActive) stringResource(R.string.active) else stringResource(R.string.disabled),
                    color = if (instructor.IsActive) {
                        colorScheme.onTertiaryContainer
                    } else {
                        colorScheme.onErrorContainer
                    },
                    background = if (instructor.IsActive) {
                        colorScheme.tertiaryContainer
                    } else {
                        colorScheme.errorContainer
                    }
                )

                StatusChip(
                    text = if (instructor.IsApproved) {
                        stringResource(R.string.approved)
                    } else {
                        stringResource(R.string.pending_approval)
                    },
                    color = if (instructor.IsApproved) {
                        colorScheme.onTertiaryContainer
                    } else {
                        colorScheme.onSecondaryContainer
                    },
                    background = if (instructor.IsApproved) {
                        colorScheme.tertiaryContainer
                    } else {
                        colorScheme.secondaryContainer
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        onToggleStatus(
                            instructor.UserId,
                            !instructor.IsActive
                        )
                    }
                ) {
                    Text(
                        if (instructor.IsActive) {
                            stringResource(R.string.disable_account)
                        } else {
                            stringResource(R.string.activate_account)
                        },
                        color = if (instructor.IsActive) {
                            colorScheme.error
                        } else {
                            colorScheme.tertiary
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ================= SUCCESS RATE RING =================

@Composable
private fun SuccessRateRing(
    rate: Double?
) {
    val colorScheme = MaterialTheme.colorScheme
    val progress = ((rate ?: 0.0) / 100.0)
        .coerceIn(0.0, 1.0)
        .toFloat()

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1100),
        label = "success_rate_animation"
    )

    Box(
        modifier = Modifier.size(104.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val strokeWidth = 9.dp.toPx()
            val trackColor = colorScheme.onPrimary.copy(alpha = 0.16f)
            drawArc(

                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round
                )
            )

            if (rate != null) {
                drawArc(
                    color = Color(0xFF60A5FA),
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    style = Stroke(
                        width = strokeWidth,
                        cap = StrokeCap.Round
                    )
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                if (rate != null) {
                    "${(animatedProgress * 100).toInt()}%"
                } else {
                    "—"
                },
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colorScheme.onPrimary
            )

            Text(
                stringResource(R.string.success).uppercase(),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = Color(0xFFBFDBFE)
            )
        }
    }
}

// ================= NAVIGATION COLORS =================

@Composable
private fun adminNavigationColors(): NavigationBarItemColors {
    val colorScheme = MaterialTheme.colorScheme
    return NavigationBarItemDefaults.colors(
        selectedIconColor = colorScheme.primary,
        selectedTextColor = colorScheme.primary,
        indicatorColor = colorScheme.secondaryContainer,
        unselectedIconColor = colorScheme.onSurfaceVariant,
        unselectedTextColor = colorScheme.onSurfaceVariant
    )
}

// ================= SECTION HEADER =================

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface
        )

        Text(
            subtitle,
            fontSize = 11.sp,
            color = colorScheme.onSurfaceVariant
        )
    }
}

// ================= STAT CARD =================

@Composable
private fun DashboardStatCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    value: String,
    accent: Color = Color(0xFF3159A8)
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = modifier.height(125.dp),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        ),
        border = BorderStroke(1.dp, colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = accent.copy(alpha = 0.10f),
                    modifier = Modifier.size(37.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            icon,
                            contentDescription = title,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Icon(
                    Icons.Default.BarChart,
                    contentDescription = null,
                    tint = colorScheme.outline,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    value,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onSurface
                )

                Text(
                    title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ================= STATUS CHIP =================

@Composable
private fun StatusChip(
    text: String,
    color: Color,
    background: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = background
    ) {
        Text(
            text,
            modifier = Modifier.padding(
                horizontal = 9.dp,
                vertical = 6.dp
            ),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}

// ================= SUCCESS RATE FORMAT =================

private fun formatSuccessRate(value: Double): String {
    val formatted = if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        value.toString().trimEnd('0').trimEnd('.')
    }

    return "$formatted%"
}
