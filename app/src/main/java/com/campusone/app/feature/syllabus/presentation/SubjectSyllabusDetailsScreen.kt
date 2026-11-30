package com.campusone.app.feature.syllabus.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.data.TopicProgressDto
import com.campusone.app.feature.syllabus.data.UnitDetailDto
import com.campusone.app.ui.components.*
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectSyllabusDetailsScreen(
    subjectName: String,
    onBackClick: () -> Unit,
    viewModel: SubjectSyllabusDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val mutationInProgress by viewModel.mutationInProgress.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(subjectName) },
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
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(CampusOneTheme.spacing.medium),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            SubjectProgressHeader(percentage = data.percentage)
                        }

                        items(data.units) { unit ->
                            UnitItem(
                                unit = unit,
                                mutationInProgress = mutationInProgress,
                                onTopicToggle = viewModel::toggleTopicCompletion
                            )
                        }
                    }
                }
                else -> Unit
            }
        }
    }
}

@Composable
fun SubjectProgressHeader(percentage: Double) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Subject Progress", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LinearProgressIndicator(
                progress = (percentage / 100).toFloat(),
                modifier = Modifier.weight(1f).height(12.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            Text(
                text = "${"%.0f".format(percentage)}%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun UnitItem(
    unit: UnitDetailDto,
    mutationInProgress: String?,
    onTopicToggle: (String, Boolean) -> Unit
) {
    var expanded by remember { mutableStateOf(true) }

    CampusOneCard {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Unit ${unit.orderIndex}: ${unit.title}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${"%.0f".format(unit.percentage)}% complete",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand"
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    unit.topics.forEach { topic ->
                        TopicItem(
                            topic = topic,
                            isMutating = mutationInProgress == topic.id,
                            onToggle = { onTopicToggle(topic.id, topic.isCompleted) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TopicItem(
    topic: TopicProgressDto,
    isMutating: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isMutating) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        } else {
            Checkbox(
                checked = topic.isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            )
        }
        Text(
            text = topic.title,
            style = MaterialTheme.typography.bodyLarge,
            color = if (topic.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}
