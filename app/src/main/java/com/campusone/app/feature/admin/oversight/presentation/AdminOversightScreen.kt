package com.campusone.app.feature.admin.oversight.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.feature.admin.oversight.data.AdminAttendanceSessionDetailsDto
import com.campusone.app.feature.admin.oversight.data.AdminClassSessionSummaryDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOversightScreen(
    onBackClick: () -> Unit,
    viewModel: AdminOversightViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    state.attendanceDetails?.let { details ->
        AttendanceDetailsDialog(details, viewModel::clearAttendance)
    }
    if (state.loadingAttendance) {
        AlertDialog(
            onDismissRequest = viewModel::clearAttendance,
            title = { Text("Loading attendance") },
            text = { CircularProgressIndicator() },
            confirmButton = {}
        )
    }
    state.attendanceError?.let { error ->
        AlertDialog(
            onDismissRequest = viewModel::clearAttendance,
            title = { Text("Attendance unavailable") },
            text = { Text(error) },
            confirmButton = {
                TextButton(onClick = viewModel::clearAttendance) { Text("Close") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Class & Attendance Oversight") },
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
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1 to "Today", 7 to "7 days", 30 to "30 days").forEach { (days, label) ->
                    FilterChip(
                        selected = state.rangeDays == days,
                        onClick = { viewModel.selectRange(days) },
                        label = { Text(label) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(null to "All", "SCHEDULED" to "Scheduled", "COMPLETED" to "Completed", "CANCELLED" to "Cancelled")
                    .forEach { (status, label) ->
                        FilterChip(
                            selected = state.status == status,
                            onClick = { viewModel.selectStatus(status) },
                            label = { Text(label) }
                        )
                    }
            }
            Text("${state.totalElements} class sessions", style = MaterialTheme.typography.labelLarge)
            if (state.loading && state.sessions.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            state.error?.let { error ->
                Text(error, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = viewModel::loadClasses) { Text("Retry") }
            }
            if (!state.loading && state.sessions.isEmpty() && state.error == null) {
                Text("No class sessions match this date range and status.")
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.sessions, key = AdminClassSessionSummaryDto::id) { session ->
                    androidx.compose.material3.Card(
                        modifier = Modifier.fillMaxWidth().clickable { viewModel.loadAttendance(session.id) }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(session.subjectName, style = MaterialTheme.typography.titleMedium)
                            Text("${session.sessionDate} · ${session.startTime}–${session.endTime}")
                            Text("${session.programName} · ${session.cohortStartYear} · Section ${session.sectionName} · ${session.roomName}")
                            Text("Teacher: ${session.teacherName}")
                            Text(
                                session.status,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                "View attendance",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    enabled = state.page > 0 && !state.loading,
                    onClick = { viewModel.changePage(state.page - 1) }
                ) { Text("Previous") }
                Text(if (state.totalPages == 0) "0 / 0" else "${state.page + 1} / ${state.totalPages}")
                TextButton(
                    enabled = state.page + 1 < state.totalPages && !state.loading,
                    onClick = { viewModel.changePage(state.page + 1) }
                ) { Text("Next") }
            }
        }
    }
}

@Composable
private fun AttendanceDetailsDialog(
    details: AdminAttendanceSessionDetailsDto,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Attendance · ${details.session.subjectName}") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "${details.session.sessionDate} · ${details.session.programName} · " +
                        "${details.session.cohortStartYear} · Section ${details.session.sectionName}"
                )
                Text("Present: ${details.presentCount} · Absent: ${details.absentCount}")
                if (details.records.isEmpty()) {
                    Text("Attendance has not been marked for this session.")
                } else {
                    details.records.forEach { record ->
                        Column {
                            Text(record.fullName, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${record.enrollmentNumber} · ${if (record.present) "Present" else "Absent"}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
