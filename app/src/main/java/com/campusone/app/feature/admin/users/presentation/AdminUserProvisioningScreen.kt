package com.campusone.app.feature.admin.users.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.users.data.DepartmentOptionDto
import com.campusone.app.feature.admin.users.data.SectionOptionDto
import com.campusone.app.ui.components.CampusOnePrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUserProvisioningScreen(
    onBackClick: () -> Unit,
    onManageUsersClick: () -> Unit,
    viewModel: AdminUserProvisioningViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create User") },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onBackClick) {
                        androidx.compose.material3.Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onManageUsersClick) {
                        Text("Manage", color = MaterialTheme.colorScheme.onPrimary)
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Provision a college account. The user can sign in using email OTP.",
                style = MaterialTheme.typography.bodyMedium
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = state.role == ProvisioningRole.TEACHER,
                    onClick = { viewModel.selectRole(ProvisioningRole.TEACHER) },
                    label = { Text("Teacher") }
                )
                FilterChip(
                    selected = state.role == ProvisioningRole.STUDENT,
                    onClick = { viewModel.selectRole(ProvisioningRole.STUDENT) },
                    label = { Text("Student") }
                )
            }

            OutlinedTextField(
                value = state.fullName,
                onValueChange = viewModel::updateFullName,
                label = { Text("Full name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.email,
                onValueChange = viewModel::updateEmail,
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            when (state.role) {
                ProvisioningRole.TEACHER -> {
                    OutlinedTextField(
                        value = state.employeeId,
                        onValueChange = viewModel::updateEmployeeId,
                        label = { Text("Employee ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OptionDropdown(
                        label = "Department",
                        selectedLabel = state.selectedDepartment?.name,
                        options = state.departments,
                        optionLabel = DepartmentOptionDto::name,
                        enabled = !state.loadingOptions && !state.saving,
                        onSelected = viewModel::selectDepartment
                    )
                }
                ProvisioningRole.STUDENT -> {
                    OutlinedTextField(
                        value = state.enrollmentNumber,
                        onValueChange = viewModel::updateEnrollmentNumber,
                        label = { Text("Enrollment number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OptionDropdown(
                        label = "Section",
                        selectedLabel = state.selectedSection?.label,
                        options = state.sections,
                        optionLabel = SectionOptionDto::label,
                        enabled = !state.loadingOptions && !state.saving,
                        onSelected = viewModel::selectSection
                    )
                }
            }

            if (state.loadingOptions) {
                androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            state.createdUser?.let { user ->
                Text(
                    text = "${user.fullName} was created as ${user.role}. They can sign in with email OTP.",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(4.dp))
            CampusOnePrimaryButton(
                text = if (state.role == ProvisioningRole.TEACHER) "Create Teacher" else "Create Student",
                onClick = viewModel::submit,
                isLoading = state.saving,
                enabled = !state.loadingOptions && !state.saving &&
                    (state.role != ProvisioningRole.TEACHER || state.departments.isNotEmpty()) &&
                    (state.role != ProvisioningRole.STUDENT || state.sections.isNotEmpty()),
                modifier = Modifier.fillMaxWidth()
            )
            if (state.error != null && !state.loadingOptions) {
                TextButton(onClick = viewModel::loadOptions) {
                    Text("Reload options")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> OptionDropdown(
    label: String,
    selectedLabel: String?,
    options: List<T>,
    optionLabel: (T) -> String,
    enabled: Boolean,
    onSelected: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedLabel.orEmpty(),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            placeholder = { Text(if (options.isEmpty()) "No $label options available" else "Select $label") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
