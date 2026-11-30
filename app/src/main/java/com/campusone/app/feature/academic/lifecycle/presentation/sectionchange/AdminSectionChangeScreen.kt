package com.campusone.app.feature.academic.lifecycle.presentation.sectionchange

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
fun AdminSectionChangeScreen(
    onBackClick: () -> Unit,
    onSuccess: (String) -> Unit,
    viewModel: AdminSectionChangeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val targetSectionId by viewModel.targetSectionId.collectAsState()
    val reason by viewModel.reason.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val result by viewModel.result.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(result) {
        result?.let {
            if (it is Resource.Success) {
                Toast.makeText(context, "Section changed", Toast.LENGTH_SHORT).show()
                onSuccess(it.data!!.operationId)
            } else if (it is Resource.Error) {
                Toast.makeText(context, it.message ?: "Failed", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Change Section") },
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
                                Text(text = "Current Section", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(text = "Section ID: ${current.sectionId}")
                            }
                        }

                        OutlinedTextField(
                            value = targetSectionId,
                            onValueChange = viewModel::onSectionIdChange,
                            label = { Text("Target Section ID") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = reason,
                            onValueChange = viewModel::onReasonChange,
                            label = { Text("Reason for Change") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        CampusOnePrimaryButton(
                            text = "Update Section",
                            onClick = viewModel::submit,
                            isLoading = isSubmitting,
                            enabled = targetSectionId.isNotBlank()
                        )
                    }
                }
            }
        }
    }
}
