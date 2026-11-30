package com.campusone.app.feature.dashboard.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.campusone.app.ui.components.CampusOneCard
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllModulesScreen(
    userRole: String,
    onBackClick: () -> Unit,
    onModuleClick: (String) -> Unit
) {
    val modules = getModulesForRole(userRole)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("All Modules") },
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
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            items(modules) { module ->
                ModuleTile(
                    title = module.title,
                    icon = module.icon,
                    onClick = { onModuleClick(module.id) }
                )
            }
        }
    }
}

@Composable
fun ModuleTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    CampusOneCard(onClick = onClick) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, style = MaterialTheme.typography.titleSmall)
        }
    }
}

data class ModuleItem(val id: String, val title: String, val icon: ImageVector)

fun getModulesForRole(role: String): List<ModuleItem> {
    val common = listOf(
        ModuleItem("timetable", "Timetable", Icons.Default.CalendarToday),
        ModuleItem("notices", "Notices", Icons.Default.Notifications),
        ModuleItem("events", "Events", Icons.Default.Event),
        ModuleItem("attendance", "Attendance", Icons.Default.CheckCircle),
        ModuleItem("syllabus", "Syllabus", Icons.Default.Book)
    )
    
    return when (role) {
        "TEACHER" -> common + listOf(
            ModuleItem("manage_notices", "My Notices", Icons.Default.EditNote),
            ModuleItem("manage_events", "My Events", Icons.Default.EventNote)
        )
        "ADMIN" -> common + listOf(
            ModuleItem("admin_user_provisioning", "Create Users", Icons.Default.PersonAdd),
            ModuleItem("admin_master_data", "Master Data", Icons.Default.AccountTree),
            ModuleItem("admin_oversight", "Class Oversight", Icons.Default.Visibility),
            ModuleItem("admin_academic", "Academic Lifecycle", Icons.Default.School),
            ModuleItem("admin_communication", "Communication Admin", Icons.Default.Chat),
            ModuleItem("bulk_promotion", "Bulk Promotion", Icons.Default.Groups),
            ModuleItem("manage_notices", "Notice Approval", Icons.Default.CheckCircle),
            ModuleItem("manage_events", "Event Approval", Icons.Default.EventAvailable),
            ModuleItem("admin_syllabus", "Syllabus Mgmt", Icons.Default.MenuBook)
        )
        else -> common
    }
}
