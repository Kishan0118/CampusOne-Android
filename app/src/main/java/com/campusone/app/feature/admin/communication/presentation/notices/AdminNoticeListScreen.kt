package com.campusone.app.feature.admin.communication.presentation.notices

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
import com.campusone.app.feature.notices.data.NoticeDto
import com.campusone.app.ui.components.*
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminNoticeListScreen(
    onBackClick: () -> Unit,
    onNoticeClick: (String) -> Unit,
    viewModel: AdminNoticeListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val selectedStatus by viewModel.status.collectAsState()

    val statuses = listOf("DRAFT", "PUBLISHED")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Notices") },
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
                        Button(onClick = { viewModel.loadNotices() }) { Text("Retry") }
                    }
                    is Resource.Success -> {
                        val notices = state.data?.content ?: emptyList()
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(notices) { notice ->
                                AdminNoticeItem(
                                    notice = notice,
                                    onPublishClick = { viewModel.publishNotice(notice.id) },
                                    onClick = { onNoticeClick(notice.id) }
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
fun AdminNoticeItem(
    notice: NoticeDto,
    onPublishClick: () -> Unit,
    onClick: () -> Unit
) {
    CampusOneCard(onClick = onClick) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                CampusOneStatusBadge(text = notice.status, status = if (notice.status == "PUBLISHED") CampusOneStatus.SUCCESS else CampusOneStatus.WARNING)
                if (notice.status == "DRAFT") {
                    CampusOneTextButton(text = "Publish", onClick = onPublishClick)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = notice.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = "By ${notice.publisherName}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
