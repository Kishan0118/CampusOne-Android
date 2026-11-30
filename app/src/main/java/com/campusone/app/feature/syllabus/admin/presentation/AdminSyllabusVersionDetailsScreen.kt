package com.campusone.app.feature.syllabus.admin.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.data.AdminTopicDto
import com.campusone.app.feature.syllabus.data.AdminUnitDto
import com.campusone.app.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSyllabusVersionDetailsScreen(
    onBackClick: () -> Unit,
    onEditUnitClick: (String, String) -> Unit,
    onEditTopicClick: (String, String, String?) -> Unit,
    viewModel: AdminSyllabusVersionDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val isMutating by viewModel.isMutating.collectAsState()
    val mutationResult by viewModel.mutationResult.collectAsState()
    val context = LocalContext.current

    var showPublishDialog by remember { mutableStateOf(false) }

    LaunchedEffect(mutationResult) {
        mutationResult?.let {
            if (it is Resource.Success) {
                Toast.makeText(context, "Version Published", Toast.LENGTH_SHORT).show()
            } else if (it is Resource.Error) {
                Toast.makeText(context, it.message ?: "Operation failed", Toast.LENGTH_LONG).show()
            }
            viewModel.resetMutationResult()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Version Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (state is Resource.Success && state.data?.status == "DRAFT") {
                        IconButton(onClick = { showPublishDialog = true }) {
                            Icon(Icons.Default.Publish, contentDescription = "Publish")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (state) {
                is Resource.Loading -> CampusOneProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is Resource.Error -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = state.message ?: "Error", color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.loadDetails() }) { Text("Retry") }
                }
                is Resource.Success -> {
                    val details = state.data!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        VersionHeaderCard(details = details)

                        CampusOneSectionHeader(title = "Syllabus Structure")

                        details.units.forEach { unit ->
                            AdminUnitItem(
                                unit = unit,
                                isDraft = details.status == "DRAFT",
                                onEditClick = { onEditUnitClick(unit.id, unit.title) },
                                onTopicEditClick = { topicId, title, desc -> 
                                    onEditTopicClick(topicId, title, desc)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPublishDialog) {
        AlertDialog(
            onDismissRequest = { showPublishDialog = false },
            title = { Text("Publish Syllabus") },
            text = { Text("Are you sure you want to publish this syllabus version? It will become immutable and active for students.") },
            confirmButton = {
                CampusOnePrimaryButton(
                    text = "Confirm",
                    onClick = {
                        viewModel.publish()
                        showPublishDialog = false
                    },
                    isLoading = isMutating
                )
            },
            dismissButton = {
                CampusOneTextButton(text = "Cancel", onClick = { showPublishDialog = false })
            }
        )
    }
}

@Composable
fun VersionHeaderCard(details: com.campusone.app.feature.syllabus.data.AdminSyllabusVersionDetailDto) {
    CampusOneCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = details.subjectName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                CampusOneStatusBadge(
                    text = details.status,
                    status = when(details.status) {
                        "PUBLISHED" -> CampusOneStatus.SUCCESS
                        "ARCHIVED" -> CampusOneStatus.INFO
                        else -> CampusOneStatus.WARNING
                    }
                )
            }
            Text(text = "Version ${details.versionNumber}", style = MaterialTheme.typography.bodyMedium)
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            DetailRow(label = "Created By", value = details.createdBy ?: "System")
            DetailRow(label = "Created On", value = details.createdAt.split("T")[0])
            details.publishedAt?.let {
                DetailRow(label = "Published On", value = it.split("T")[0])
            }
        }
    }
}

@Composable
fun AdminUnitItem(
    unit: AdminUnitDto,
    isDraft: Boolean,
    onEditClick: () -> Unit,
    onTopicEditClick: (String, String, String?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Unit ${unit.orderIndex}: ${unit.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (isDraft) {
                IconButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Unit", modifier = Modifier.size(20.dp))
                }
            }
        }

        unit.topics.forEach { topic ->
            AdminTopicItem(
                topic = topic, 
                isDraft = isDraft, 
                onEditClick = { onTopicEditClick(topic.id, topic.title, topic.description) }
            )
        }
        Divider(modifier = Modifier.padding(vertical = 8.dp))
    }
}

@Composable
fun AdminTopicItem(
    topic: AdminTopicDto,
    isDraft: Boolean,
    onEditClick: () -> Unit
) {
    CampusOneCard(modifier = Modifier.padding(start = 16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = topic.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                topic.description?.let {
                    Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
            if (isDraft) {
                IconButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Topic", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}
