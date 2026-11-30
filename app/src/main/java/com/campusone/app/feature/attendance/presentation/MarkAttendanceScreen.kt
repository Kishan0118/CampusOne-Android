package com.campusone.app.feature.attendance.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.attendance.data.StudentAttendanceStatusDto
import com.campusone.app.ui.components.*
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkAttendanceScreen(
    onBackClick: () -> Unit,
    viewModel: MarkAttendanceViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val roster by viewModel.editableRoster.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val submissionResult by viewModel.submissionResult.collectAsState()
    val context = LocalContext.current

    var showConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(submissionResult) {
        submissionResult?.let {
            if (it is Resource.Success) {
                Toast.makeText(context, "Attendance submitted successfully", Toast.LENGTH_SHORT).show()
                onBackClick()
            } else if (it is Resource.Error) {
                Toast.makeText(context, it.message ?: "Submission failed", Toast.LENGTH_LONG).show()
            }
            viewModel.resetSubmissionResult()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mark Attendance") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.markAllPresent() }) {
                        Text("All Present", color = MaterialTheme.colorScheme.onPrimary)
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
                        Text(text = state.message ?: "Error loading roster", color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(CampusOneTheme.spacing.small))
                        CampusOneSecondaryButton(text = "Retry", onClick = { viewModel.loadRoster() })
                    }
                }
                is Resource.Success -> {
                    val data = state.data!!
                    Column(modifier = Modifier.fillMaxSize()) {
                        AttendanceHeader(
                            subject = data.subjectName,
                            date = data.sessionDate,
                            presentCount = roster.count { it.isPresent == true },
                            totalCount = roster.size
                        )

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(CampusOneTheme.spacing.medium),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(roster) { student ->
                                StudentAttendanceItem(
                                    student = student,
                                    onStatusChange = { isPresent ->
                                        viewModel.onAttendanceChange(student.studentId, isPresent)
                                    }
                                )
                            }
                        }

                        PaddingValues(CampusOneTheme.spacing.medium).let {
                            Box(modifier = Modifier.padding(it)) {
                                CampusOnePrimaryButton(
                                    text = "Review & Submit",
                                    onClick = { showConfirmDialog = true },
                                    isLoading = isSubmitting
                                )
                            }
                        }
                    }
                }
                else -> Unit
            }
        }
    }

    if (showConfirmDialog) {
        val presentCount = roster.count { it.isPresent == true }
        val absentCount = roster.size - presentCount
        
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirm Submission") },
            text = {
                Text("You are about to submit attendance:\n\nPresent: $presentCount\nAbsent: $absentCount\nTotal: ${roster.size}")
            },
            confirmButton = {
                CampusOnePrimaryButton(
                    text = "Confirm & Submit",
                    onClick = {
                        viewModel.submitAttendance()
                        showConfirmDialog = false
                    },
                    modifier = Modifier.width(IntrinsicSize.Min)
                )
            },
            dismissButton = {
                CampusOneTextButton(text = "Cancel", onClick = { showConfirmDialog = false })
            }
        )
    }
}

@Composable
fun AttendanceHeader(
    subject: String,
    date: String,
    presentCount: Int,
    totalCount: Int
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CampusOneTheme.spacing.medium)
        ) {
            Text(text = subject, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(text = date, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(text = "Present: $presentCount", fontWeight = FontWeight.Bold)
                Text(text = "Total: $totalCount")
            }
        }
    }
}

@Composable
fun StudentAttendanceItem(
    student: StudentAttendanceStatusDto,
    onStatusChange: (Boolean) -> Unit
) {
    CampusOneCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = student.studentName, style = MaterialTheme.typography.titleMedium)
                Text(text = student.enrollmentNumber, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }

            Row {
                FilterChip(
                    selected = student.isPresent == true,
                    onClick = { onStatusChange(true) },
                    label = { Text("Present") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CampusOneTheme.success.copy(alpha = 0.2f),
                        selectedLabelColor = CampusOneTheme.success
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilterChip(
                    selected = student.isPresent == false,
                    onClick = { onStatusChange(false) },
                    label = { Text("Absent") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CampusOneTheme.error.copy(alpha = 0.2f),
                        selectedLabelColor = CampusOneTheme.error
                    )
                )
            }
        }
    }
}

// Add these to CampusOneTheme extension or object if not there
private val CampusOneTheme.success: androidx.compose.ui.graphics.Color
    @Composable
    @ReadOnlyComposable
    get() = com.campusone.app.ui.theme.CampusOneSuccess

private val CampusOneTheme.error: androidx.compose.ui.graphics.Color
    @Composable
    @ReadOnlyComposable
    get() = com.campusone.app.ui.theme.CampusOneError
