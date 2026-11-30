package com.campusone.app.feature.syllabus.presentation.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.common.Resource
import com.campusone.app.ui.components.CampusOnePrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTopicEditScreen(
    onBackClick: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: AdminTopicEditViewModel = hiltViewModel()
) {
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val result by viewModel.result.collectAsState()

    LaunchedEffect(result) {
        if (result is Resource.Success) {
            onSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Topic") },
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
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = viewModel::onTitleChange,
                label = { Text("Topic Title") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSubmitting
            )

            OutlinedTextField(
                value = description,
                onValueChange = viewModel::onDescChange,
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSubmitting,
                minLines = 3
            )

            if (result is Resource.Error) {
                Text(text = result?.message ?: "Error", color = MaterialTheme.colorScheme.error)
            }

            CampusOnePrimaryButton(
                text = "Save Changes",
                onClick = viewModel::submit,
                isLoading = isSubmitting
            )
        }
    }
}
