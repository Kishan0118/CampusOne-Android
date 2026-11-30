package com.campusone.app.feature.notices.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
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
fun NoticeDetailsScreen(
    onBackClick: () -> Unit,
    onEditClick: (String) -> Unit,
    viewModel: NoticeDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val isAdmin by viewModel.isAdmin.collectAsState()
    val isMutating by viewModel.isMutating.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notice Details") },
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
                        Text(text = state.message ?: "Error loading notice", color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(CampusOneTheme.spacing.small))
                        CampusOneSecondaryButton(text = "Retry", onClick = { viewModel.loadNotice() })
                    }
                }
                is Resource.Success -> {
                    val notice = state.data!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CampusOneStatusBadge(
                                text = notice.category,
                                status = if (notice.category == "EMERGENCY") CampusOneStatus.ERROR else CampusOneStatus.INFO
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (notice.isImportant) {
                                    CampusOneStatusBadge(text = "IMPORTANT", status = CampusOneStatus.WARNING)
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                CampusOneStatusBadge(
                                    text = notice.status,
                                    status = if (notice.status == "PUBLISHED") CampusOneStatus.SUCCESS else CampusOneStatus.WARNING
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = notice.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Text(
                            text = "Created by ${notice.publisherName} on ${notice.createdAt.split("T")[0]}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Text(
                            text = notice.content,
                            style = MaterialTheme.typography.bodyLarge,
                            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.2
                        )
                        
                        if (notice.attachments.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(32.dp))
                            Text(text = "Attachments", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            notice.attachments.forEach { attachment ->
                                CampusOneCard(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.AttachFile, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(text = attachment.fileName, style = MaterialTheme.typography.bodyMedium)
                                            Text(
                                                text = "${attachment.fileSize / 1024} KB",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (isAdmin) {
                            Spacer(modifier = Modifier.height(32.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (notice.status == "DRAFT") {
                                    CampusOnePrimaryButton(
                                        text = "Publish",
                                        onClick = { viewModel.publishNotice() },
                                        isLoading = isMutating,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                CampusOneSecondaryButton(
                                    text = "Edit",
                                    onClick = { onEditClick(notice.id) },
                                    enabled = !isMutating,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
