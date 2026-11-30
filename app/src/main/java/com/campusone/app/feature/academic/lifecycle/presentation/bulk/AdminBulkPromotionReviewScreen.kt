package com.campusone.app.feature.academic.lifecycle.presentation.bulk

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.campusone.app.core.common.Resource
import com.campusone.app.ui.components.CampusOnePrimaryButton
import com.campusone.app.ui.components.CampusOneSectionHeader
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminBulkPromotionReviewScreen(
    onBackClick: () -> Unit,
    onSuccess: (String) -> Unit,
    viewModel: AdminBulkPromotionViewModel
) {
    val selectedStudents by viewModel.selectedStudents.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val submissionResult by viewModel.submissionResult.collectAsState()
    val context = LocalContext.current

    var reason by remember { mutableStateOf("Yearly Promotion") }

    LaunchedEffect(submissionResult) {
        submissionResult?.let {
            if (it is Resource.Success) {
                Toast.makeText(context, "Bulk promotion initiated", Toast.LENGTH_SHORT).show()
                onSuccess(it.data!!.operationId)
            } else if (it is Resource.Error) {
                Toast.makeText(context, it.message ?: "Failed", Toast.LENGTH_LONG).show()
            }
            viewModel.resetResult()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bulk Review") },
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
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CampusOneSectionHeader(title = "Selected Students (${selectedStudents.size})")
                }
                items(selectedStudents.toList()) { student ->
                    Text(text = "${student.fullName} (${student.enrollmentNumber})", style = MaterialTheme.typography.bodyMedium)
                }
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason for Promotion") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Box(modifier = Modifier.padding(16.dp)) {
                CampusOnePrimaryButton(
                    text = "Confirm Bulk Promotion",
                    onClick = { viewModel.submitBulkPromotion(reason) },
                    isLoading = isSubmitting
                )
            }
        }
    }
}
