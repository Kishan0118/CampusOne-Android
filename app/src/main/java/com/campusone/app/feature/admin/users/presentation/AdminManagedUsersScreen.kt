package com.campusone.app.feature.admin.users.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.feature.admin.users.data.ManagedUserDto

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AdminManagedUsersScreen(
    onBackClick: () -> Unit,
    viewModel: AdminManagedUsersViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var selectedUser by remember { mutableStateOf<ManagedUserDto?>(null) }

    state.selectedUserDetails?.let { user ->
        AlertDialog(
            onDismissRequest = viewModel::clearUserDetails,
            title = { Text(user.fullName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(user.email)
                    Text("Role: ${user.roles.joinToString()}")
                    Text("Status: ${if (user.active) "Active" else "Suspended"}")
                    Text("Created: ${user.createdAt}")
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::clearUserDetails) { Text("Close") }
            }
        )
    }
    if (state.loadingDetails) {
        AlertDialog(
            onDismissRequest = viewModel::clearUserDetails,
            title = { Text("Loading user details") },
            text = { CircularProgressIndicator() },
            confirmButton = {}
        )
    }

    selectedUser?.let { user ->
        val activating = !user.active
        AlertDialog(
            onDismissRequest = { selectedUser = null },
            title = { Text(if (activating) "Restore account?" else "Suspend account?") },
            text = {
                Text(
                    if (activating) "${user.fullName} will be able to sign in again."
                    else "${user.fullName} will be signed out and will not be able to sign in."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedUser = null
                        viewModel.updateStatus(user, activating)
                    }
                ) { Text(if (activating) "Restore" else "Suspend") }
            },
            dismissButton = {
                TextButton(onClick = { selectedUser = null }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Users") },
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
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.searchInput,
                onValueChange = viewModel::updateSearchInput,
                label = { Text("Search name or email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = viewModel::applySearch) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(state.role == null, { viewModel.selectRole(null) }, label = { Text("All") })
                FilterChip(state.role == "TEACHER", { viewModel.selectRole("TEACHER") }, label = { Text("Teachers") })
                FilterChip(state.role == "STUDENT", { viewModel.selectRole("STUDENT") }, label = { Text("Students") })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(state.active == null, { viewModel.selectActive(null) }, label = { Text("Any status") })
                FilterChip(state.active == true, { viewModel.selectActive(true) }, label = { Text("Active") })
                FilterChip(state.active == false, { viewModel.selectActive(false) }, label = { Text("Suspended") })
            }
            Text("${state.totalElements} accounts", style = MaterialTheme.typography.labelLarge)

            if (state.loading && state.users.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            state.error?.let { error ->
                Text(error, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = viewModel::loadUsers) { Text("Retry") }
            }
            if (!state.loading && state.users.isEmpty() && state.error == null) {
                Text("No accounts match the selected filters.", style = MaterialTheme.typography.bodyMedium)
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.users, key = ManagedUserDto::id) { user ->
                    ManagedUserRow(
                        user = user,
                        busy = state.changingStatusFor == user.id,
                        enabled = state.changingStatusFor == null,
                        onDetailsClick = { viewModel.loadUserDetails(user.id) },
                        onStatusClick = { selectedUser = user }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    enabled = state.page > 0 && !state.loading,
                    onClick = { viewModel.changePage(state.page - 1) }
                ) { Text("Previous") }
                Text(if (state.totalPages == 0) "0 / 0" else "${state.page + 1} / ${state.totalPages}")
                TextButton(
                    enabled = state.page + 1 < state.totalPages && !state.loading,
                    onClick = { viewModel.changePage(state.page + 1) }
                ) { Text("Next") }
            }
        }
    }
}

@Composable
private fun ManagedUserRow(
    user: ManagedUserDto,
    busy: Boolean,
    enabled: Boolean,
    onDetailsClick: () -> Unit,
    onStatusClick: () -> Unit
) {
    androidx.compose.material3.Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(user.fullName, style = MaterialTheme.typography.titleMedium)
                Text(user.email, style = MaterialTheme.typography.bodySmall)
                Text(
                    "${user.roles.joinToString()} · ${if (user.active) "Active" else "Suspended"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (user.active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                TextButton(onClick = onDetailsClick, enabled = enabled) {
                    Text("Details")
                }
                if (busy) {
                    CircularProgressIndicator()
                } else {
                    TextButton(onClick = onStatusClick, enabled = enabled) {
                        Text(if (user.active) "Suspend" else "Restore")
                    }
                }
            }
        }
    }
}
