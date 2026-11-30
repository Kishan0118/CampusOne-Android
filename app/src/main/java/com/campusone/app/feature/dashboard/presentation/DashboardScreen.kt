package com.campusone.app.feature.dashboard.presentation

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.common.Resource
import com.campusone.app.ui.components.CampusOneCard
import com.campusone.app.ui.components.CampusOneModuleCard
import com.campusone.app.ui.components.CampusOnePrimaryButton
import com.campusone.app.ui.components.CampusOneSecondaryButton
import com.campusone.app.ui.components.CampusOneSectionHeader
import com.campusone.app.ui.components.CampusOneStatus
import com.campusone.app.ui.components.CampusOneStatusBadge
import com.campusone.app.ui.components.CampusOneTextButton
import com.campusone.app.ui.components.CampusOneProgressIndicator
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onClassesClick: () -> Unit,
    onSyllabusClick: () -> Unit,
    onNoticesClick: () -> Unit,
    onEventsClick: () -> Unit,
    onAllModulesClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CampusOne", style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(onClick = onProfileClick) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profile"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            when (state) {
                is Resource.Loading -> {
                    CampusOneProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is Resource.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CampusOneCard(modifier = Modifier.fillMaxWidth(0.9f)) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.medium)
                            ) {
                                Text(
                                    text = state.message ?: "An error occurred",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                CampusOnePrimaryButton(text = "Retry", onClick = { viewModel.loadDashboard() })
                            }
                        }
                    }
                }
                is Resource.Success -> {
                    val dashboardData = state.data!!
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(CampusOneTheme.spacing.medium),
                        verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.medium)
                    ) {
                        item {
                            CampusOneCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Good morning,",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f)
                                        )
                                        Spacer(modifier = Modifier.height(CampusOneTheme.spacing.extraSmall))
                                        Text(
                                            text = dashboardData.userRole,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    IconButton(
                                        onClick = { onAllModulesClick(dashboardData.userRole) },
                                        modifier = Modifier.background(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                            shape = MaterialTheme.shapes.medium
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.GridView,
                                            contentDescription = "All Modules",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.small)) {
                                CampusOneSecondaryButton(
                                    text = "Notices",
                                    onClick = onNoticesClick,
                                    modifier = Modifier.weight(1f)
                                )
                                CampusOneSecondaryButton(
                                    text = "Events",
                                    onClick = onEventsClick,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        dashboardData.adminData?.let { adminData ->
                            item {
                                CampusOneModuleCard(title = "College overview") {
                                    Column(verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.small)) {
                                        MetricRow("Active students", adminData.activeStudents)
                                        MetricRow("Active teachers", adminData.activeTeachers)
                                        MetricRow("Classes today", adminData.classesToday)
                                        MetricRow("Unpublished notices", adminData.unpublishedNotices)
                                        MetricRow("Unpublished events", adminData.unpublishedEvents)
                                    }
                                }
                            }
                        }

                        if (dashboardData.attendanceSummary != null) {
                            item {
                                CampusOneModuleCard(title = "Attendance") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "${"%.1f".format(dashboardData.attendanceSummary.percentage)}%",
                                                style = MaterialTheme.typography.displayLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "Overall Attendance",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                                            )
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "Held: ${dashboardData.attendanceSummary.totalHeld}",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            Text(
                                                text = "Attended: ${dashboardData.attendanceSummary.totalAttended}",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (dashboardData.syllabusProgress != null) {
                            item {
                                CampusOneModuleCard(
                                    title = "Syllabus Progress",
                                    onClick = onSyllabusClick
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.small)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${"%.1f".format(dashboardData.syllabusProgress.percentage)}% complete",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "${dashboardData.syllabusProgress.completedTopics} / ${dashboardData.syllabusProgress.totalTopics} Topics",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = (dashboardData.syllabusProgress.percentage / 100).toFloat(),
                                            modifier = Modifier.fillMaxWidth().height(8.dp),
                                            color = MaterialTheme.colorScheme.primary,
                                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                            strokeCap = StrokeCap.Round
                                        )
                                    }
                                }
                            }
                        }

                        if (dashboardData.todayClasses.isNotEmpty()) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CampusOneSectionHeader(title = "Today's Classes", modifier = Modifier.weight(1f))
                                    CampusOneTextButton(text = "View All", onClick = onClassesClick)
                                }
                            }
                            items(dashboardData.todayClasses) { classSession ->
                                CampusOneCard(onClick = {}) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = classSession.subjectName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${classSession.startTime} - ${classSession.endTime} | ${classSession.roomName}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                            )
                                            Text(
                                                text = classSession.teacherName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                            )
                                        }
                                        CampusOneStatusBadge(
                                            text = classSession.status,
                                            status = when (classSession.status) {
                                                "SCHEDULED" -> CampusOneStatus.INFO
                                                "COMPLETED" -> CampusOneStatus.SUCCESS
                                                "CANCELLED" -> CampusOneStatus.ERROR
                                                else -> CampusOneStatus.WARNING
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
                            item {
                                CampusOneCard {
                                    Text(
                                        text = "No classes scheduled today.",
                                        modifier = Modifier.padding(vertical = 16.dp),
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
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

@Composable
private fun MetricRow(label: String, value: Long) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}
