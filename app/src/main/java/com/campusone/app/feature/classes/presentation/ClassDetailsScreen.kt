package com.campusone.app.feature.classes.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.classes.data.ClassSessionDto
import com.campusone.app.ui.components.*
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassDetailsScreen(
    onBackClick: () -> Unit,
    onMarkAttendanceClick: (String) -> Unit,
    viewModel: ClassDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val mutationState by viewModel.mutationState.collectAsState()
    val canManage by viewModel.canManage.collectAsState()
    
    var showCancelDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Class Details") },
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
                        Text(text = state.message ?: "Error loading details", color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(CampusOneTheme.spacing.small))
                        CampusOneSecondaryButton(text = "Retry", onClick = { viewModel.loadDetails() })
                    }
                }
                is Resource.Success -> {
                    val classSession = state.data!!
                    ClassDetailsContent(
                        classSession = classSession,
                        canManage = canManage,
                        onMarkAttendanceClick = { onMarkAttendanceClick(classSession.id) },
                        onCancelClick = { showCancelDialog = true }
                    )
                }
                else -> Unit
            }
        }
    }

    if (showCancelDialog) {
        CancelRequestDialog(
            onDismiss = { showCancelDialog = false },
            onConfirm = { reason ->
                viewModel.requestCancellation(reason)
                showCancelDialog = false
            },
            isLoading = mutationState is Resource.Loading
        )
    }
}

@Composable
fun ClassDetailsContent(
    classSession: ClassSessionDto,
    canManage: Boolean,
    onMarkAttendanceClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(CampusOneTheme.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.medium)
    ) {
        Text(
            text = classSession.subjectName,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        CampusOneCard {
            Column(verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.small)) {
                DetailItem(label = "Date", value = classSession.sessionDate)
                DetailItem(label = "Time", value = "${classSession.startTime} - ${classSession.endTime}")
                DetailItem(label = "Room", value = classSession.roomName)
                DetailItem(label = "Teacher", value = classSession.teacherName)
                DetailItem(label = "Section", value = classSession.sectionName)
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Status: ",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                    CampusOneStatusBadge(
                        text = classSession.status,
                        status = when(classSession.status) {
                            "SCHEDULED" -> CampusOneStatus.INFO
                            "COMPLETED" -> CampusOneStatus.SUCCESS
                            "CANCELLED" -> CampusOneStatus.ERROR
                            else -> CampusOneStatus.WARNING
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        if (canManage) {
            if (classSession.status == "SCHEDULED" || classSession.status == "ONGOING") {
                CampusOnePrimaryButton(
                    text = "Mark Attendance",
                    onClick = onMarkAttendanceClick
                )
                Spacer(modifier = Modifier.height(CampusOneTheme.spacing.small))
            }
            
            if (classSession.status == "SCHEDULED") {
                CampusOneSecondaryButton(
                    text = "Request Cancellation",
                    onClick = onCancelClick
                )
            }
        }
    }
}

@Composable
fun DetailItem(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CancelRequestDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    isLoading: Boolean
) {
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Request Cancellation") },
        text = {
            Column {
                Text("Provide a reason for the cancellation request.")
                Spacer(modifier = Modifier.height(CampusOneTheme.spacing.small))
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
            }
        },
        confirmButton = {
            CampusOnePrimaryButton(
                text = "Submit",
                onClick = { onConfirm(reason) },
                enabled = reason.isNotBlank() && !isLoading,
                isLoading = isLoading,
                modifier = Modifier.width(IntrinsicSize.Min)
            )
        },
        dismissButton = {
            CampusOneTextButton(onClick = onDismiss, text = "Cancel")
        }
    )
}
