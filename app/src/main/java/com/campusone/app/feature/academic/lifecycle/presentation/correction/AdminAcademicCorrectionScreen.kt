package com.campusone.app.feature.academic.lifecycle.presentation.correction

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.common.Resource
import com.campusone.app.ui.components.*
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAcademicCorrectionScreen(
    onBackClick: () -> Unit,
    onSuccess: (String) -> Unit,
    viewModel: AdminCorrectionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val reason by viewModel.reason.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val result by viewModel.result.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(result) {
        result?.let {
            if (it is Resource.Success) {
                Toast.makeText(context, "Correction applied", Toast.LENGTH_SHORT).show()
                onSuccess(it.data!!.operationId)
            } else if (it is Resource.Error) {
                Toast.makeText(context, it.message ?: "Correction failed", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Academic Correction") },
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
                is Resource.Error -> Text("Error loading state", modifier = Modifier.align(Alignment.Center))
                is Resource.Success -> {
                    val current = state.data!!
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CampusOneCard {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = "Current State", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(text = "Semester: ${current.semesterNumber}")
                                Text(text = "Status: ${current.enrollmentStatus}")
                            }
                        }

                        Text(text = "This correction will restore the student's academic state to the selected historical record.", style = MaterialTheme.typography.bodySmall)

                        OutlinedTextField(
                            value = reason,
                            onValueChange = viewModel::onReasonChange,
                            label = { Text("Reason for Correction") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        CampusOnePrimaryButton(
                            text = "Apply Correction",
                            onClick = viewModel::submit,
                            isLoading = isSubmitting
                        )
                    }
                }
            }
        }
    }
}
