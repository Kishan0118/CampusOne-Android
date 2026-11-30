package com.campusone.app.feature.attendance.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.common.Resource
import com.campusone.app.ui.components.*
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceSummaryScreen(
    onBackClick: () -> Unit,
    onSubjectClick: (String, String) -> Unit,
    viewModel: AttendanceSummaryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Attendance Summary") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (state) {
                is Resource.Loading -> {
                    CampusOneProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is Resource.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = state.message ?: "Error loading summary", color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(CampusOneTheme.spacing.small))
                        CampusOneSecondaryButton(text = "Retry", onClick = { viewModel.loadSummary() })
                    }
                }
                is Resource.Success -> {
                    val summary = state.data!!
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(CampusOneTheme.spacing.medium),
                        verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.medium)
                    ) {
                        item {
                            OverallAttendanceCard(
                                percentage = summary.percentage,
                                present = summary.totalAttended,
                                total = summary.totalHeld
                            )
                        }

                        item {
                            CampusOneSectionHeader(title = "Subject-wise Breakdown")
                        }

                        items(summary.subjectSummaries) { subject ->
                            SubjectAttendanceItem(
                                name = subject.subjectName,
                                percentage = subject.percentage,
                                present = subject.totalAttended,
                                total = subject.totalHeld,
                                onClick = { onSubjectClick(subject.subjectId, subject.subjectName) }
                            )
                        }

                        if (summary.subjectSummaries.isEmpty()) {
                            item {
                                Text(
                                    text = "No subject data available",
                                    modifier = Modifier.padding(vertical = 32.dp).fillMaxWidth(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OverallAttendanceCard(
    percentage: Double,
    present: Long,
    total: Long
) {
    CampusOneCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${"%.1f".format(percentage)}%",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Overall Attendance",
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "Present: $present", fontWeight = FontWeight.Bold)
                Text(text = "Absent: ${total - present}")
                Text(text = "Total: $total", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun SubjectAttendanceItem(
    name: String,
    percentage: Double,
    present: Long,
    total: Long,
    onClick: () -> Unit
) {
    CampusOneCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = "$present / $total sessions", style = MaterialTheme.typography.bodySmall)
            }
            
            Text(
                text = "${"%.0f".format(percentage)}%",
                style = MaterialTheme.typography.titleLarge,
                color = if (percentage >= 75) CampusOneTheme.success else MaterialTheme.colorScheme.error
            )
        }
    }
}

// Ensure these exist in your theme helper or access directly
private val CampusOneTheme.success: androidx.compose.ui.graphics.Color
    @Composable
    get() = com.campusone.app.ui.theme.CampusOneSuccess
