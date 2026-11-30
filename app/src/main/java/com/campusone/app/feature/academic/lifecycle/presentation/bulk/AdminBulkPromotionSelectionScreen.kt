package com.campusone.app.feature.academic.lifecycle.presentation.bulk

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
fun AdminBulkPromotionSelectionScreen(
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    viewModel: AdminBulkPromotionViewModel
) {
    val searchState by viewModel.searchState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedStudents by viewModel.selectedStudents.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bulk Selection") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (selectedStudents.isNotEmpty()) {
                        TextButton(onClick = { viewModel.clearSelection() }) {
                            Text("Clear (${selectedStudents.size})", color = MaterialTheme.colorScheme.onPrimary)
                        }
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
                placeholder = "Search students...",
                modifier = Modifier.padding(16.dp)
            )

            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (searchState) {
                    is Resource.Loading -> CampusOneProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    is Resource.Error -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = searchState.message ?: "Error", color = MaterialTheme.colorScheme.error)
                            Button(onClick = { viewModel.search() }) { Text("Retry") }
                        }
                    }
                    is Resource.Success -> {
                        val students = searchState.data?.content ?: emptyList()
                        if (students.isEmpty()) {
                            Text("No students found", modifier = Modifier.align(Alignment.Center))
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(students) { student ->
                                    SelectableStudentItem(
                                        student = student,
                                        isSelected = selectedStudents.any { it.studentId == student.studentId },
                                        onToggle = { viewModel.toggleStudentSelection(student) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedStudents.isNotEmpty()) {
                Box(modifier = Modifier.padding(16.dp)) {
                    CampusOnePrimaryButton(
                        text = "Review Selection (${selectedStudents.size})",
                        onClick = onContinueClick
                    )
                }
            }
        }
    }
}

@Composable
fun SelectableStudentItem(
    student: AdminStudentSummaryResponse,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    CampusOneCard(onClick = onToggle) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = student.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = student.enrollmentNumber, style = MaterialTheme.typography.bodySmall)
                Text(text = "Sem ${student.semesterNumber} | ${student.sectionName}", style = MaterialTheme.typography.labelSmall)
            }
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggle() }
            )
        }
    }
}
