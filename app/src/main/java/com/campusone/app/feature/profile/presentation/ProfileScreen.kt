package com.campusone.app.feature.profile.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.common.Resource
import com.campusone.app.ui.components.*
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.logoutCompleted.collect { onLogout() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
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
                        Text(text = state.message ?: "An error occurred", color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(CampusOneTheme.spacing.small))
                        CampusOneSecondaryButton(text = "Retry", onClick = { viewModel.loadProfile() })
                    }
                }
                is Resource.Success -> {
                    val profile = state.data!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(CampusOneTheme.spacing.medium),
                        verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.medium)
                    ) {
                        CampusOneCard {
                            Column(verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.small)) {
                                Text(
                                    text = profile.fullName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(text = profile.email, style = MaterialTheme.typography.bodyLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    profile.roles.forEach { role ->
                                        CampusOneStatusBadge(text = role, status = CampusOneStatus.INFO)
                                    }
                                }
                            }
                        }
                        
                        if (profile.studentProfile != null) {
                            CampusOneSectionHeader(title = "Student Details")
                            CampusOneCard {
                                Column(verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.small)) {
                                    ProfileDetailItem(label = "Enrollment Number", value = profile.studentProfile.enrollmentNumber)
                                    ProfileDetailItem(label = "Section", value = profile.studentProfile.sectionName)
                                    ProfileDetailItem(label = "Program", value = profile.studentProfile.programName)
                                }
                            }
                        }

                        if (profile.teacherProfile != null) {
                            CampusOneSectionHeader(title = "Teacher Details")
                            CampusOneCard {
                                Column(verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.small)) {
                                    ProfileDetailItem(label = "Employee ID", value = profile.teacherProfile.employeeId)
                                    ProfileDetailItem(label = "Department", value = profile.teacherProfile.departmentName)
                                }
                            }
                        }

                        CampusOneSecondaryButton(
                            text = "Log out",
                            onClick = {
                                viewModel.logout()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileDetailItem(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}
