package com.campusone.app.feature.events.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.events.data.EventDto
import com.campusone.app.ui.components.*
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsScreen(
    onBackClick: () -> Unit,
    onEditClick: (String) -> Unit,
    viewModel: EventDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val isAdmin by viewModel.isAdmin.collectAsState()
    val isMutating by viewModel.isMutating.collectAsState()
    val mutationResult by viewModel.mutationResult.collectAsState()
    val context = LocalContext.current

    var showConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(mutationResult) {
        mutationResult?.let {
            if (it is Resource.Success) {
                Toast.makeText(context, "Update successful", Toast.LENGTH_SHORT).show()
            } else if (it is Resource.Error) {
                Toast.makeText(context, it.message ?: "Operation failed", Toast.LENGTH_LONG).show()
            }
            viewModel.resetMutationResult()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Event Details") },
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
                        Text(text = state.message ?: "Error loading event", color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(CampusOneTheme.spacing.small))
                        CampusOneSecondaryButton(text = "Retry", onClick = { viewModel.loadEvent() })
                    }
                }
                is Resource.Success -> {
                    val event = state.data!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            CampusOneStatusBadge(
                                text = event.status,
                                status = when(event.status) {
                                    "PUBLISHED" -> CampusOneStatus.SUCCESS
                                    "CANCELLED" -> CampusOneStatus.ERROR
                                    else -> CampusOneStatus.WARNING
                                }
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        EventInfoRow(icon = Icons.Default.CalendarToday, text = "${event.startTime.split("T")[0]} | ${event.startTime.split("T")[1].substring(0, 5)} - ${event.endTime.split("T")[1].substring(0, 5)}")
                        EventInfoRow(icon = Icons.Default.LocationOn, text = event.venueName)
                        EventInfoRow(icon = Icons.Default.People, text = "Capacity: ${event.capacity} seats")
                        
                        if (event.registration?.userStatus != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            CampusOneStatusBadge(
                                text = "Your Status: ${event.registration.userStatus}",
                                status = if (event.registration.userStatus == "CONFIRMED") CampusOneStatus.SUCCESS else CampusOneStatus.WARNING
                            )
                            if (event.registration.seatNumber != null) {
                                Text(text = "Seat Number: ${event.registration.seatNumber}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            }
                            if (event.registration.waitlistPosition != null) {
                                Text(text = "Waitlist Position: ${event.registration.waitlistPosition}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(text = "About this event", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = event.description, style = MaterialTheme.typography.bodyLarge)
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        if (isAdmin) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (event.status == "DRAFT") {
                                        CampusOnePrimaryButton(
                                            text = "Publish",
                                            onClick = { viewModel.publishEvent() },
                                            isLoading = isMutating,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    CampusOneSecondaryButton(
                                        text = "Edit",
                                        onClick = { onEditClick(event.id) },
                                        enabled = !isMutating,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (event.status != "CANCELLED") {
                                    CampusOneSecondaryButton(
                                        text = "Cancel Event",
                                        onClick = { viewModel.adminCancelEvent() },
                                        enabled = !isMutating,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        } else if (event.status == "PUBLISHED") {
                            if (event.registration?.userStatus == null) {
                                CampusOnePrimaryButton(
                                    text = "Book Your Seat",
                                    onClick = { showConfirmDialog = true },
                                    isLoading = isMutating
                                )
                            } else {
                                CampusOneSecondaryButton(
                                    text = "Cancel Registration",
                                    onClick = { viewModel.cancelRegistration() },
                                    enabled = !isMutating
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirm Registration") },
            text = { Text("Would you like to register for this event?") },
            confirmButton = {
                CampusOnePrimaryButton(
                    text = "Confirm",
                    onClick = {
                        viewModel.register()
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
fun EventInfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}
