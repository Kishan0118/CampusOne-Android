package com.campusone.app.feature.academic.lifecycle.presentation.operation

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.common.Resource
import com.campusone.app.ui.components.*
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPromotionOperationScreen(
    onBackClick: () -> Unit,
    viewModel: AdminPromotionOperationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Operation Status") },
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
                is Resource.Loading -> CampusOneProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is Resource.Error -> Text("Failed to load operation", modifier = Modifier.align(Alignment.Center))
                is Resource.Success -> {
                    val op = state.data!!
                    Column(modifier = Modifier.fillMaxSize()) {
                        OperationHeaderCard(op = op)
                        
                        Text(
                            text = "Operation Items",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp)
                        )

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(op.items) { item ->
                                OperationItemCard(item = item)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OperationHeaderCard(op: com.campusone.app.feature.academic.lifecycle.data.dto.PromotionOperationResponse) {
    CampusOneCard(modifier = Modifier.padding(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = op.operationType, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                CampusOneStatusBadge(
                    text = op.status,
                    status = when(op.status) {
                        "COMPLETED" -> CampusOneStatus.SUCCESS
                        "FAILED" -> CampusOneStatus.ERROR
                        "RUNNING" -> CampusOneStatus.INFO
                        else -> CampusOneStatus.WARNING
                    }
                )
            }
            Divider()
            Text(text = "Requested At: ${op.requestedAt.split("T")[0]}", style = MaterialTheme.typography.bodySmall)
            if (op.completedAt != null) {
                Text(text = "Completed At: ${op.completedAt.split("T")[0]}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun OperationItemCard(item: com.campusone.app.feature.academic.lifecycle.data.dto.PromotionOperationItemResponse) {
    CampusOneCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Student ID: ${item.studentId}", style = MaterialTheme.typography.bodyMedium)
                if (item.errorMessage != null) {
                    Text(text = item.errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }
            }
            CampusOneStatusBadge(
                text = item.status,
                status = when(item.status) {
                    "PROMOTED" -> CampusOneStatus.SUCCESS
                    "FAILED" -> CampusOneStatus.ERROR
                    else -> CampusOneStatus.INFO
                }
            )
        }
    }
}
