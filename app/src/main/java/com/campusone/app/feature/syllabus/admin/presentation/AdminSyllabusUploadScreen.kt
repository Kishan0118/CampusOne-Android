package com.campusone.app.feature.syllabus.admin.presentation

import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileUpload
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
fun AdminSyllabusUploadScreen(
    onBackClick: () -> Unit,
    onUploadSuccess: (String) -> Unit,
    viewModel: AdminSyllabusUploadViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val subjectsState by viewModel.subjectsState.collectAsState()
    val selectedSubject by viewModel.selectedSubject.collectAsState()
    val fileName by viewModel.selectedFileName.collectAsState()
    val fileSize by viewModel.selectedFileSize.collectAsState()
    val isUploading by viewModel.isUploading.collectAsState()
    val uploadResult by viewModel.uploadResult.collectAsState()

    var showSubjectDialog by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let {
                val (name, size) = getFileDetails(context.contentResolver, it)
                if (size != null && size > 10 * 1024 * 1024) {
                    Toast.makeText(context, "File is too large (Max 10MB)", Toast.LENGTH_LONG).show()
                } else {
                    viewModel.onFileSelected(it, name, size)
                }
            }
        }
    )

    LaunchedEffect(uploadResult) {
        uploadResult?.let {
            if (it is Resource.Success) {
                Toast.makeText(context, "Upload successful", Toast.LENGTH_SHORT).show()
                onUploadSuccess(it.data!!.versionId)
                viewModel.resetUploadResult()
            } else if (it is Resource.Error) {
                Toast.makeText(context, it.message ?: "Upload failed", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Upload Syllabus") },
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
                .padding(CampusOneTheme.spacing.medium)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Subject Selection Section
            Column(verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.small)) {
                Text(text = "Subject", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                CampusOneCard(onClick = { if (!isUploading) showSubjectDialog = true }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(CampusOneTheme.spacing.medium),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (selectedSubject != null) {
                            Column {
                                Text(text = selectedSubject!!.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text(text = selectedSubject!!.code, style = MaterialTheme.typography.bodySmall)
                            }
                        } else {
                            Text(text = "Select Subject", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // File Selection Section
            Column(verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.small)) {
                Text(text = "Syllabus PDF", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                CampusOneCard(onClick = { if (!isUploading) filePickerLauncher.launch(arrayOf("application/pdf")) }) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(CampusOneTheme.spacing.large),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(CampusOneTheme.spacing.medium))
                        if (fileName != null) {
                            Text(text = fileName!!, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            fileSize?.let {
                                Text(text = formatFileSize(it), style = MaterialTheme.typography.labelSmall)
                            }
                        } else {
                            Text(text = "Tap to select PDF", style = MaterialTheme.typography.bodyMedium)
                            Text(text = "Maximum size: 10 MB", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            CampusOnePrimaryButton(
                text = "Upload Syllabus",
                onClick = { viewModel.upload(context.contentResolver) },
                isLoading = isUploading,
                enabled = selectedSubject != null && fileName != null && !isUploading,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showSubjectDialog) {
        AlertDialog(
            onDismissRequest = { showSubjectDialog = false },
            title = { Text("Select Subject") },
            text = {
                Box(modifier = Modifier.heightIn(max = 400.dp)) {
                    when (subjectsState) {
                        is Resource.Loading -> CampusOneProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        is Resource.Error -> Text(text = subjectsState.message ?: "Error", color = MaterialTheme.colorScheme.error)
                        is Resource.Success -> {
                            val subjects = subjectsState.data ?: emptyList()
                            if (subjects.isEmpty()) {
                                Text("No subjects found")
                            } else {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    subjects.forEach { subject ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.onSubjectSelected(subject)
                                                    showSubjectDialog = false
                                                }
                                        ) {
                                            Column(modifier = Modifier.padding(CampusOneTheme.spacing.medium)) {
                                                Text(text = subject.name, style = MaterialTheme.typography.bodyLarge)
                                                Text(text = subject.code, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                            }
                                        }
                                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                CampusOneTextButton(text = "Cancel", onClick = { showSubjectDialog = false })
            }
        )
    }
}

private fun getFileDetails(contentResolver: android.content.ContentResolver, uri: Uri): Pair<String?, Long?> {
    var name: String? = null
    var size: Long? = null
    contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
        if (cursor.moveToFirst()) {
            name = cursor.getString(nameIndex)
            size = cursor.getLong(sizeIndex)
        }
    }
    return Pair(name, size)
}

private fun formatFileSize(size: Long): String {
    val kb = size / 1024.0
    val mb = kb / 1024.0
    return if (mb >= 1.0) String.format("%.2f MB", mb) else String.format("%.2f KB", kb)
}
