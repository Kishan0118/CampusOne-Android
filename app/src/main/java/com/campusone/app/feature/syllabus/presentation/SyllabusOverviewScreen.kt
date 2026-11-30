package com.campusone.app.feature.syllabus.presentation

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.common.Resource
import com.campusone.app.ui.components.*
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusOverviewScreen(
    onBackClick: () -> Unit,
    onSubjectClick: (String, String) -> Unit,
    viewModel: SyllabusOverviewViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Syllabus") },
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
                        Text(text = state.message ?: "Error loading syllabus", color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(CampusOneTheme.spacing.small))
                        CampusOneSecondaryButton(text = "Retry", onClick = { viewModel.loadSyllabus() })
                    }
                }
                is Resource.Success -> {
                    val data = state.data!!
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(CampusOneTheme.spacing.medium),
                        verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.medium)
                    ) {
                        item {
                            OverallSyllabusCard(
                                percentage = data.percentage,
                                completed = data.completedTopics,
                                total = data.totalTopics
                            )
                        }

                        item {
                            CampusOneSectionHeader(title = "Subjects")
                        }

                        items(data.subjects) { subject ->
                            SubjectProgressItem(
                                name = subject.name,
                                code = subject.code,
                                percentage = subject.percentage,
                                onClick = { onSubjectClick(subject.id, subject.name) }
                            )
                        }

                        if (data.subjects.isEmpty()) {
                            item {
                                Text(
                                    text = "No subjects available in your current syllabus",
                                    modifier = Modifier.padding(vertical = 32.dp).fillMaxWidth(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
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
fun OverallSyllabusCard(
    percentage: Double,
    completed: Long,
    total: Long
) {
    CampusOneCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "${"%.1f".format(percentage)}%",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Overall Syllabus Progress",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Text(
                    text = "$completed / $total Topics",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(CampusOneTheme.spacing.small))
            LinearProgressIndicator(
                progress = (percentage / 100).toFloat(),
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}

@Composable
fun SubjectProgressItem(
    name: String,
    code: String,
    percentage: Double,
    onClick: () -> Unit
) {
    CampusOneCard(onClick = onClick) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text = code, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
                Text(
                    text = "${"%.0f".format(percentage)}%",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            LinearProgressIndicator(
                progress = (percentage / 100).toFloat(),
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}
