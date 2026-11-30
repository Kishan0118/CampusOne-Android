package com.campusone.app.feature.academic.lifecycle.presentation.promotion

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
fun AdminPromotionScreen(
    onBackClick: () -> Unit,
    onSuccess: (String) -> Unit,
    viewModel: AdminPromotionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val targetSectionId by viewModel.targetSectionId.collectAsState()
    val reason by viewModel.reason.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val result by viewModel.promotionResult.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(result) {
        result?.let {
            if (it is Resource.Success) {
                Toast.makeText(context, "Promotion successful", Toast.LENGTH_SHORT).show()
                onSuccess(it.data!!.operationId)
            } else if (it is Resource.Error) {
                Toast.makeText(context, it.message ?: "Promotion failed", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Promote Student") },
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
                is Resource.Error -> Text("Failed to load state", modifier = Modifier.align(Alignment.Center))
                is Resource.Success -> {
                    val current = state.data!!
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CampusOneCard {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = "Current Academic Context", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Divider()
                                Text(text = "Semester: ${current.semesterNumber}")
                                Text(text = "Section: ${current.sectionId}")
                                Text(text = "Status: ${current.enrollmentStatus}")
                            }
                        }

                        Text(text = "Promotion Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                        OutlinedTextField(
                            value = targetSectionId,
                            onValueChange = viewModel::onSectionIdChange,
                            label = { Text("Target Section ID (Optional)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = reason,
                            onValueChange = viewModel::onReasonChange,
                            label = { Text("Reason for Promotion") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        CampusOnePrimaryButton(
                            text = "Confirm Promotion",
                            onClick = viewModel::promote,
                            isLoading = isSubmitting
                        )
                    }
                }
            }
        }
    }
}
