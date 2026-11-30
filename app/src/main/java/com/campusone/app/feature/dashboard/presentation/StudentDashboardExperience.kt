package com.campusone.app.feature.dashboard.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.navigation.Screen
import com.campusone.app.feature.dashboard.data.DashboardResponseDto
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun StudentDashboardRouter(
    onClassesClick: () -> Unit,
    onClassClick: (String) -> Unit,
    onAttendanceClick: () -> Unit,
    onSyllabusClick: () -> Unit,
    onNoticesClick: () -> Unit,
    onNoticeClick: (String) -> Unit,
    onEventsClick: () -> Unit,
    onEventClick: (String) -> Unit,
    onAllModulesClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    onStudentRoleDetected: (Boolean) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val dashboard = state.data
    val isStudent = dashboard?.userRole.equals("STUDENT", ignoreCase = true)

    LaunchedEffect(dashboard?.userRole) {
        if (dashboard != null) {
            onStudentRoleDetected(isStudent)
        }
    }

    if (isStudent && dashboard != null) {
        StudentDashboardScreen(
            dashboard = dashboard,
            onClassesClick = onClassesClick,
            onClassClick = onClassClick,
            onAttendanceClick = onAttendanceClick,
            onSyllabusClick = onSyllabusClick,
            onNoticesClick = onNoticesClick,
            onNoticeClick = onNoticeClick,
            onEventsClick = onEventsClick,
            onEventClick = onEventClick,
            onAllModulesClick = onAllModulesClick,
            onProfileClick = onProfileClick
        )
    } else {
        DashboardScreen(
            onClassesClick = onClassesClick,
            onSyllabusClick = onSyllabusClick,
            onNoticesClick = onNoticesClick,
            onEventsClick = onEventsClick,
            onAllModulesClick = onAllModulesClick,
            onProfileClick = onProfileClick,
            viewModel = viewModel
        )
    }
}

@Composable
private fun StudentDashboardScreen(
    dashboard: DashboardResponseDto,
    onClassesClick: () -> Unit,
    onClassClick: (String) -> Unit,
    onAttendanceClick: () -> Unit,
    onSyllabusClick: () -> Unit,
    onNoticesClick: () -> Unit,
    onNoticeClick: (String) -> Unit,
    onEventsClick: () -> Unit,
    onEventClick: (String) -> Unit,
    onAllModulesClick: (String) -> Unit,
    onProfileClick: () -> Unit
) {
    val navy = MaterialTheme.colorScheme.primary

    Scaffold(
        topBar = {
            Surface(color = navy) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "CampusOne",
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "STUDENT PORTAL",
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f),
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.2.sp
                        )
                    }
                    IconButton(onClick = onProfileClick) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Open profile",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 8 })
                ) {
                    StudentWelcomeCard(
                        onModulesClick = { onAllModulesClick("STUDENT") }
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeading(
                        title = "Quick access",
                        action = "All modules",
                        onAction = { onAllModulesClick("STUDENT") }
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StudentQuickAction("Timetable", Icons.Default.CalendarMonth, onClassesClick)
                        StudentQuickAction("Attendance", Icons.Default.CheckCircle, onAttendanceClick)
                        StudentQuickAction("Syllabus", Icons.AutoMirrored.Filled.MenuBook, onSyllabusClick)
                        StudentQuickAction("Notices", Icons.Default.Campaign, onNoticesClick)
                        StudentQuickAction("Events", Icons.Default.Event, onEventsClick)
                    }
                }
            }

            if (dashboard.attendanceSummary != null || dashboard.syllabusProgress != null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeading(title = "Your progress")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            dashboard.attendanceSummary?.let { attendance ->
                                ProgressSummaryCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Attendance",
                                    percentage = attendance.percentage,
                                    detail = "${attendance.totalAttended} / ${attendance.totalHeld} classes",
                                    icon = Icons.Default.CheckCircle
                                )
                            }
                            dashboard.syllabusProgress?.let { syllabus ->
                                ProgressSummaryCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Syllabus",
                                    percentage = syllabus.percentage,
                                    detail = "${syllabus.completedTopics} / ${syllabus.totalTopics} topics",
                                    icon = Icons.AutoMirrored.Filled.MenuBook
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeading(
                        title = "Today's classes",
                        action = "View timetable",
                        onAction = onClassesClick
                    )
                    if (dashboard.todayClasses.isEmpty()) {
                        EmptyScheduleCard()
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            dashboard.todayClasses.take(4).forEach { classSession ->
                                ClassScheduleCard(
                                    subject = classSession.subjectName,
                                    time = "${formatClassTime(classSession.startTime)} - ${formatClassTime(classSession.endTime)}",
                                    location = classSession.roomName,
                                    teacher = classSession.teacherName,
                                    status = classSession.status,
                                    onClick = { onClassClick(classSession.id) }
                                )
                            }
                        }
                    }
                }
            }

            if (dashboard.notices.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeading(
                            title = "Campus updates",
                            action = "See all",
                            onAction = onNoticesClick
                        )
                        dashboard.notices.take(2).forEach { notice ->
                            CompactUpdateCard(
                                icon = Icons.Default.Campaign,
                                title = notice.title,
                                subtitle = notice.publishedAt.take(10),
                                onClick = { onNoticeClick(notice.id) }
                            )
                        }
                    }
                }
            }

            if (dashboard.upcomingEvents.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeading(
                            title = "Coming up",
                            action = "All events",
                            onAction = onEventsClick
                        )
                        dashboard.upcomingEvents.take(2).forEach { event ->
                            CompactUpdateCard(
                                icon = Icons.Default.Event,
                                title = event.title,
                                subtitle = "${event.startTime.take(10)}  •  ${event.venueName}",
                                onClick = { onEventClick(event.id) }
                            )
                        }
                    }
                }
            }

            item {
                StudentModuleFooter(onClick = { onAllModulesClick("STUDENT") })
            }
        }
    }
}

@Composable
private fun StudentWelcomeCard(onModulesClick: () -> Unit) {
    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }
    val today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.84f),
                        Color(0xFF345C87)
                    )
                )
            )
            .clickable(onClick = onModulesClick)
            .padding(22.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        color = Color.White.copy(alpha = 0.76f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Your campus, at a glance",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.size(46.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.padding(11.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = today,
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "STUDENT",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentQuickAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(92.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                modifier = Modifier.size(42.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ProgressSummaryCard(
    modifier: Modifier,
    title: String,
    percentage: Double,
    detail: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    val targetProgress = (percentage / 100.0).coerceIn(0.0, 1.0).toFloat()
    val progress by animateFloatAsState(targetValue = targetProgress, label = "$title progress")
    val percentLabel = "${percentage.coerceIn(0.0, 100.0).toInt()}%"

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = percentLabel,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            )
        }
    }
}

@Composable
private fun SectionHeading(
    title: String,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (action != null && onAction != null) {
            Text(
                text = action,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ClassScheduleCard(
    subject: String,
    time: String,
    location: String,
    teacher: String,
    status: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .width(74.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                    .padding(vertical = 10.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = time.substringBefore(" - "),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = subject,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOf(location, teacher).filter { it.isNotBlank() }.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$time  •  ${status.replace('_', ' ').lowercase().replaceFirstChar { it.titlecase() }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyScheduleCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                modifier = Modifier.size(46.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Column {
                Text("A little breathing room", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "No classes scheduled today.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CompactUpdateCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Default.Event,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun StudentModuleFooter(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Everything in one place", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Open your student modules",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Default.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

private fun formatClassTime(value: String): String {
    val time = value.substringAfter('T', value).take(5)
    return time.ifBlank { value }
}

enum class StudentBottomTab {
    HOME,
    SCHEDULE,
    MODULES,
    NOTICES,
    PROFILE
}

fun studentBottomTabFor(route: String?): StudentBottomTab? = when (route) {
    Screen.Dashboard.route -> StudentBottomTab.HOME
    Screen.Timetable.route -> StudentBottomTab.SCHEDULE
    Screen.AttendanceSummary.route,
    Screen.EventList.route,
    Screen.SyllabusOverview.route,
    Screen.AllModules.route -> StudentBottomTab.MODULES
    Screen.NoticeList.route -> StudentBottomTab.NOTICES
    Screen.Profile.route -> StudentBottomTab.PROFILE
    else -> null
}

@Composable
fun StudentBottomNavigationBar(
    selectedTab: StudentBottomTab,
    onTabSelected: (StudentBottomTab) -> Unit
) {
    val tabs = listOf(
        Triple(StudentBottomTab.HOME, "Home", Icons.Default.Home),
        Triple(StudentBottomTab.SCHEDULE, "Schedule", Icons.Default.CalendarMonth),
        Triple(StudentBottomTab.MODULES, "Modules", Icons.Default.Apps),
        Triple(StudentBottomTab.NOTICES, "Notices", Icons.Default.Campaign),
        Triple(StudentBottomTab.PROFILE, "Profile", Icons.Default.Person)
    )

    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        tabs.forEach { (tab, label, icon) ->
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onTabSelected(tab) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) }
            )
        }
    }
}
