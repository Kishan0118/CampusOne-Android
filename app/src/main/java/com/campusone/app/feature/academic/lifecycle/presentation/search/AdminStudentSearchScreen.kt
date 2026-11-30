package com.campusone.app.feature.academic.lifecycle.presentation.search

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
import com.campusone.app.feature.academic.lifecycle.data.dto.AdminStudentSummaryResponse
import com.campusone.app.ui.components.*
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminStudentSearchScreen(
    onBackClick: () -> Unit,
    onStudentClick: (String) -> Unit,
    viewModel: AdminStudentSearchViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search Students") },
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
            CampusOneSearchField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = "Name or Enrollment Number",
                modifier = Modifier.padding(16.dp)
            )

            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (state) {
                    is Resource.Loading -> {
                        CampusOneProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    is Resource.Error -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = state.message ?: "Error loading students", color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(CampusOneTheme.spacing.small))
                            CampusOneSecondaryButton(text = "Retry", onClick = { viewModel.search() })
                        }
                    }
                    is Resource.Success -> {
                        val students = state.data?.content ?: emptyList()
                        if (students.isEmpty()) {
                            Text(
                                text = "No students found",
                                modifier = Modifier.align(Alignment.Center),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(students) { student ->
                                    StudentSummaryItem(
                                        student = student,
                                        onClick = { onStudentClick(student.studentId) }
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
fun StudentSummaryItem(
    student: AdminStudentSummaryResponse,
    onClick: () -> Unit
) {
    CampusOneCard(onClick = onClick) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = student.fullName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Enrollment: ${student.enrollmentNumber}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampusOneStatusBadge(text = student.programName, status = CampusOneStatus.INFO)
                CampusOneStatusBadge(text = "Sem ${student.semesterNumber}", status = CampusOneStatus.INFO)
                CampusOneStatusBadge(text = student.sectionName, status = CampusOneStatus.INFO)
            }
        }
    }
}
