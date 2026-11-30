package com.campusone.app.feature.syllabus.admin.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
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
import com.campusone.app.feature.syllabus.data.AdminSyllabusVersionSummaryDto
import com.campusone.app.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSyllabusVersionListScreen(
    onBackClick: () -> Unit,
    onVersionClick: (String) -> Unit,
    onUploadClick: () -> Unit,
    viewModel: AdminSyllabusVersionListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val selectedStatus by viewModel.status.collectAsState()
    val currentPage by viewModel.currentPage.collectAsState()

    val statuses = listOf("DRAFT", "PUBLISHED", "ARCHIVED")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Syllabus Management") },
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
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onUploadClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Upload Syllabus")
            }
        },
        bottomBar = {
            state.data?.let { page ->
                if (page.totalPages > 1) {
                    Surface(
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(8.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CampusOneTextButton(
                                text = "Previous",
                                onClick = viewModel::previousPage,
                                enabled = currentPage > 0 && state !is Resource.Loading
                            )
                            Text(
                                text = "Page ${currentPage + 1} of ${page.totalPages}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            CampusOneTextButton(
                                text = "Next",
                                onClick = viewModel::nextPage,
                                enabled = currentPage < page.totalPages - 1 && state !is Resource.Loading
                            )
                        }
                    }
                }
            }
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
                    is Resource.Error -> Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = state.message ?: "Error", color = MaterialTheme.colorScheme.error)
                        Button(onClick = { viewModel.loadVersions() }) { Text("Retry") }
                    }
                    is Resource.Success -> {
                        val versions = state.data?.content ?: emptyList()
                        if (versions.isEmpty()) {
                            Text(
                                text = "No syllabus versions found",
                                modifier = Modifier.align(Alignment.Center),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(versions) { version ->
                                    SyllabusVersionItem(
                                        version = version,
                                        onClick = { onVersionClick(version.versionId) }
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
fun SyllabusVersionItem(
    version: AdminSyllabusVersionSummaryDto,
    onClick: () -> Unit
) {
    CampusOneCard(onClick = onClick) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                CampusOneStatusBadge(
                    text = version.status,
                    status = when(version.status) {
                        "PUBLISHED" -> CampusOneStatus.SUCCESS
                        "ARCHIVED" -> CampusOneStatus.INFO
                        else -> CampusOneStatus.WARNING
                    }
                )
                Text(text = "v${version.versionNumber}", style = MaterialTheme.typography.labelMedium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = version.subjectName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = version.subjectCode, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Created: ${version.createdAt.split("T")[0]}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            version.publishedAt?.let {
                Text(
                    text = "Published: ${it.split("T")[0]}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}
