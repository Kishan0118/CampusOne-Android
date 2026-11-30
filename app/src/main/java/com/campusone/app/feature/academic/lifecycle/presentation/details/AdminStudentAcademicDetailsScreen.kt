package com.campusone.app.feature.academic.lifecycle.presentation.details

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.campusone.app.feature.academic.lifecycle.data.dto.AcademicHistoryResponse
import com.campusone.app.feature.academic.lifecycle.data.dto.AcademicStateResponse
import com.campusone.app.ui.components.*
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminStudentAcademicDetailsScreen(
    onBackClick: () -> Unit,
    onPromoteClick: (String) -> Unit,
    onSectionChangeClick: (String) -> Unit,
    onCorrectionClick: (String) -> Unit,
    viewModel: AdminStudentAcademicDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val history by viewModel.history.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Academic Details") },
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
                    val data = state.data!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CurrentStateCard(data = data)
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CampusOnePrimaryButton(
                                text = "Promote",
                                onClick = { onPromoteClick(data.studentId) },
                                modifier = Modifier.weight(1f)
                            )
                            CampusOneSecondaryButton(
                                text = "Move Section",
                                onClick = { onSectionChangeClick(data.studentId) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        CampusOneSectionHeader(title = "Academic History")
                        
                        when (history) {
                            is Resource.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                            is Resource.Error -> Text("Failed to load history", color = MaterialTheme.colorScheme.error)
                            is Resource.Success -> {
                                history.data?.forEach { record ->
                                    HistoryItem(
                                        record = record,
                                        onCorrectionClick = { onCorrectionClick(record.id) }
                                    )
                                }
                                if (history.data.isNullOrEmpty()) {
                                    Text("No history available", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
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
fun CurrentStateCard(data: AcademicStateResponse) {
    CampusOneCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Current State", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            DetailRow(label = "Semester", value = "Semester ${data.semesterNumber}")
            DetailRow(label = "Section", value = "Section ID: ${data.sectionId}") // Ideally section name
            DetailRow(label = "Status", value = data.enrollmentStatus)
            DetailRow(label = "Version", value = data.version.toString())
            DetailRow(label = "Effective From", value = data.effectiveFrom.split("T")[0])
        }
    }
}

@Composable
fun HistoryItem(record: AcademicHistoryResponse, onCorrectionClick: () -> Unit) {
    CampusOneCard {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Semester ${record.semesterNumber}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                CampusOneTextButton(text = "Correct", onClick = onCorrectionClick)
            }
            Text(text = "From: ${record.effectiveFrom.split("T")[0]} To: ${record.effectiveTo?.split("T")?.get(0) ?: "Present"}", style = MaterialTheme.typography.bodySmall)
            Text(text = "Status: ${record.enrollmentStatus}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
