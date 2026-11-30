package com.campusone.app.feature.classes.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.classes.data.ClassSessionDto
import com.campusone.app.ui.components.*
import com.campusone.app.ui.theme.CampusOneTheme
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(
    onClassClick: (String) -> Unit,
    viewModel: ClassesViewModel = hiltViewModel()
) {
    val classesState by viewModel.classesState.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Timetable") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            DateSelector(
                selectedDate = selectedDate,
                onDateSelected = viewModel::onDateSelected
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (classesState) {
                    is Resource.Loading -> {
                        CampusOneProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    is Resource.Error -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = classesState.message ?: "Error loading classes", color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(CampusOneTheme.spacing.small))
                            CampusOneSecondaryButton(text = "Retry", onClick = { viewModel.loadClasses() })
                        }
                    }
                    is Resource.Success -> {
                        val classes = classesState.data ?: emptyList()
                        if (classes.isEmpty()) {
                            Text(
                                text = "No classes scheduled for this day",
                                modifier = Modifier.align(Alignment.Center),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(CampusOneTheme.spacing.medium),
                                verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.medium)
                            ) {
                                items(classes) { classSession ->
                                    ClassItem(
                                        classSession = classSession,
                                        onClick = { onClassClick(classSession.id) }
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
fun DateSelector(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    val dates = remember {
        val today = LocalDate.now()
        (-7..7).map { today.plusDays(it.toLong()) }
    }

    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = CampusOneTheme.spacing.small),
        horizontalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.small),
        contentPadding = PaddingValues(horizontal = CampusOneTheme.spacing.medium)
    ) {
        items(dates) { date ->
            val isSelected = date == selectedDate
            DateCard(
                date = date,
                isSelected = isSelected,
                onClick = { onDateSelected(date) }
            )
        }
    }
}

@Composable
fun DateCard(
    date: LocalDate,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
        ),
        modifier = Modifier
            .width(60.dp)
            .height(80.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = date.dayOfMonth.toString(),
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ClassItem(
    classSession: ClassSessionDto,
    onClick: () -> Unit
) {
    CampusOneCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.width(80.dp)) {
                Text(
                    text = classSession.startTime,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = classSession.endTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            
            VerticalDivider(
                modifier = Modifier.height(40.dp).padding(horizontal = CampusOneTheme.spacing.small),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = classSession.subjectName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${classSession.teacherName} | ${classSession.roomName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            CampusOneStatusBadge(
                text = classSession.status,
                status = when(classSession.status) {
                    "SCHEDULED" -> CampusOneStatus.INFO
                    "COMPLETED" -> CampusOneStatus.SUCCESS
                    "CANCELLED" -> CampusOneStatus.ERROR
                    else -> CampusOneStatus.WARNING
                }
            )
        }
    }
}
