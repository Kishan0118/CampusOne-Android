package com.campusone.app.feature.admin.communication.presentation.events

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.campusone.app.feature.events.data.EventDto
import com.campusone.app.ui.components.*
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEventListScreen(
    onBackClick: () -> Unit,
    onEventClick: (String) -> Unit,
    viewModel: AdminEventListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val selectedStatus by viewModel.status.collectAsState()

    val statuses = listOf("DRAFT", "PUBLISHED", "CANCELLED")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Events") },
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
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            LazyRow(
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedStatus == null,
                        onClick = { viewModel.onStatusChange(null) },
                        label = { Text("All") }
                    )
                }
                items(statuses) { status ->
                    FilterChip(
                        selected = selectedStatus == status,
                        onClick = { viewModel.onStatusChange(status) },
                        label = { Text(status) }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (state) {
                    is Resource.Loading -> CampusOneProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    is Resource.Error -> Column(modifier = Modifier.align(Alignment.Center)) {
                        Text(text = "Error", color = MaterialTheme.colorScheme.error)
                        Button(onClick = { viewModel.loadEvents() }) { Text("Retry") }
                    }
                    is Resource.Success -> {
                        val events = state.data?.content ?: emptyList()
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(events) { event ->
                                AdminEventItem(
                                    event = event,
                                    onPublishClick = { viewModel.publishEvent(event.id) },
                                    onCancelClick = { viewModel.cancelEvent(event.id) },
                                    onClick = { onEventClick(event.id) }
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
fun AdminEventItem(
    event: EventDto,
    onPublishClick: () -> Unit,
    onCancelClick: () -> Unit,
    onClick: () -> Unit
) {
    CampusOneCard(onClick = onClick) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                CampusOneStatusBadge(
                    text = event.status,
                    status = when(event.status) {
                        "PUBLISHED" -> CampusOneStatus.SUCCESS
                        "CANCELLED" -> CampusOneStatus.ERROR
                        else -> CampusOneStatus.WARNING
                    }
                )
                Row {
                    if (event.status == "DRAFT") {
                        CampusOneTextButton(text = "Publish", onClick = onPublishClick)
                    }
                    if (event.status != "CANCELLED") {
                        CampusOneTextButton(text = "Cancel", onClick = onCancelClick)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = event.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = event.venueName, style = MaterialTheme.typography.bodySmall)
        }
    }
}
