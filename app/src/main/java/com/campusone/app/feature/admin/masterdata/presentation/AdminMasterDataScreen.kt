package com.campusone.app.feature.admin.masterdata.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.feature.admin.masterdata.data.*
import com.campusone.app.feature.admin.masterdata.domain.MasterDataSnapshot
import com.campusone.app.feature.admin.masterdata.domain.MasterDataType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMasterDataScreen(
    onBackClick: () -> Unit,
    viewModel: AdminMasterDataViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showCreate by remember { mutableStateOf(false) }
    var statusChange by remember { mutableStateOf<Triple<MasterDataType, String, Boolean>?>(null) }
    LaunchedEffect(state.createSucceeded) {
        if (state.createSucceeded) {
            showCreate = false
            viewModel.acknowledgeCreateSuccess()
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Master Data") },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                viewModel.prepareCreate()
                showCreate = true
            }) { Icon(Icons.Default.Add, "Add") }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            ScrollableTabRow(selectedTabIndex = state.type.ordinal) {
                MasterDataType.values().forEach { type ->
                    Tab(selected = state.type == type, onClick = { viewModel.selectType(type) }, text = { Text(type.label()) })
                }
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
            state.success?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 16.dp)) }
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            else {
                val empty = state.type.items(state.data).isEmpty()
                if (empty) Text("No ${state.type.label().lowercase()} records yet.", modifier = Modifier.padding(16.dp))
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.type.items(state.data)) { item ->
                        MasterDataItem(item, state.type) { id, active ->
                            statusChange = Triple(state.type, id, active)
                        }
                    }
                }
            }
            if (!state.loading && state.error != null) TextButton(onClick = viewModel::load, modifier = Modifier.padding(horizontal = 16.dp)) { Text("Retry") }
        }
    }
    if (showCreate) {
        CreateMasterDataDialog(
            type = state.type,
            data = state.data,
            saving = state.saving,
            error = state.error,
            onDismiss = { showCreate = false },
            onCreate = { form ->
                when (state.type) {
                    MasterDataType.DEPARTMENT -> viewModel.createDepartment(form.name, form.code)
                    MasterDataType.PROGRAM -> viewModel.createProgram(form.name, form.code, form.departmentId, form.number)
                    MasterDataType.ACADEMIC_YEAR -> viewModel.createAcademicYear(form.name, form.start, form.end)
                    MasterDataType.SEMESTER -> viewModel.createSemester(form.yearId, form.number, form.term, form.start, form.end)
                    MasterDataType.COHORT -> viewModel.createCohort(form.programId, form.start, form.end)
                    MasterDataType.SECTION -> viewModel.createSection(form.cohortId, form.semesterId, form.name)
                }
            }
        )
    }
    statusChange?.let { (type, id, currentActive) ->
        AlertDialog(
            onDismissRequest = { statusChange = null },
            title = { Text("Change active status?") },
            text = { Text("This operation is checked by the server and may be rejected when dependent records exist.") },
            confirmButton = { TextButton(onClick = {
                viewModel.setActive(type, id, !currentActive)
                statusChange = null
            }) { Text(if (currentActive) "Deactivate" else "Activate") } },
            dismissButton = { TextButton(onClick = { statusChange = null }) { Text("Cancel") } }
        )
    }
}

private fun MasterDataType.label() = name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
private fun MasterDataType.items(data: MasterDataSnapshot): List<Any> = when (this) {
    MasterDataType.DEPARTMENT -> data.departments
    MasterDataType.PROGRAM -> data.programs
    MasterDataType.ACADEMIC_YEAR -> data.academicYears
    MasterDataType.SEMESTER -> data.semesters
    MasterDataType.COHORT -> data.cohorts
    MasterDataType.SECTION -> data.sections
}

@Composable
private fun MasterDataItem(item: Any, type: MasterDataType, onStatus: (String, Boolean) -> Unit) {
    val text: String
    val id: String
    val active: Boolean?
    when (item) {
        is DepartmentDto -> { id = item.id; text = "${item.name}${item.code?.let { " ($it)" } ?: ""}"; active = item.active }
        is ProgramDto -> { id = item.id; text = "${item.name} · ${item.departmentName} · ${item.durationSemesters} semesters"; active = item.active }
        is AcademicYearDto -> { id = item.id; text = "${item.name} · ${item.startDate} to ${item.endDate}"; active = null }
        is SemesterDto -> { id = item.id; text = "${item.termName} · Semester ${item.semesterNumber} · ${item.academicYearName}"; active = item.active }
        is CohortDto -> { id = item.id; text = "${item.programName} · ${item.startYear}-${item.expectedEndYear}"; active = null }
        is SectionDto -> { id = item.id; text = "${item.name} · ${item.cohortStartYear} · Semester ${item.semesterNumber}"; active = item.active }
        else -> return
    }
    ElevatedCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) { Text(text); active?.let { Text(if (it) "Active" else "Inactive", color = if (it) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error) } }
            if (active != null) TextButton(onClick = { onStatus(id, active) }) { Text(if (active) "Deactivate" else "Activate") }
        }
    }
}

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun CreateMasterDataDialog(
        type: MasterDataType,
        data: MasterDataSnapshot,
        saving: Boolean,
        error: String?,
        onDismiss: () -> Unit,
        onCreate: (MasterDataForm) -> Unit
    ) {
        var name by remember { mutableStateOf("") }
        var code by remember { mutableStateOf("") }
        var start by remember { mutableStateOf("") }
        var end by remember { mutableStateOf("") }
        var term by remember { mutableStateOf("") }
        var number by remember { mutableStateOf("") }
        var department by remember { mutableStateOf<DepartmentDto?>(null) }
        var year by remember { mutableStateOf<AcademicYearDto?>(null) }
        var program by remember { mutableStateOf<ProgramDto?>(null) }
        var cohort by remember { mutableStateOf<CohortDto?>(null) }
        var semester by remember { mutableStateOf<SemesterDto?>(null) }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Add ${type.label()}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (type) {
                        MasterDataType.DEPARTMENT -> {
                            Field("Name", name) { name = it }; Field("Code (optional)", code) { code = it }
                        }
                        MasterDataType.PROGRAM -> {
                            Field("Name", name) { name = it }; Field("Code (optional)", code) { code = it }
                            Choice("Department", department?.name, data.departments.filter { it.active }) { department = it }
                            Field("Duration in semesters", number) { number = it }
                        }
                        MasterDataType.ACADEMIC_YEAR -> {
                            Field("Name", name) { name = it }; Field("Start date (YYYY-MM-DD)", start) { start = it }; Field("End date (YYYY-MM-DD)", end) { end = it }
                        }
                        MasterDataType.SEMESTER -> {
                            Choice("Academic year", year?.name, data.academicYears) { year = it }
                            Field("Semester number", number) { number = it }; Field("Term name", term) { term = it }
                            Field("Start date (YYYY-MM-DD)", start) { start = it }; Field("End date (YYYY-MM-DD)", end) { end = it }
                        }
                        MasterDataType.COHORT -> {
                            Choice("Program", program?.name, data.programs.filter { it.active }) { program = it }
                            Field("Start year", start) { start = it }; Field("Expected end year", end) { end = it }
                        }
                        MasterDataType.SECTION -> {
                            Choice("Cohort", cohort?.let { "${it.programName} · ${it.startYear}" }, data.cohorts) { cohort = it }
                            Choice("Current semester", semester?.let { "${it.academicYearName} · ${it.termName}" }, data.semesters.filter { it.active }) { semester = it }
                            Field("Name", name) { name = it }
                        }
                    }
                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = !saving, onClick = {
                    onCreate(MasterDataForm(
                        name, code, start, end, term, number,
                        department?.id, year?.id, program?.id, cohort?.id, semester?.id
                    ))
                }) { Text(if (saving) "Saving..." else "Create") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
        )
    }

    private data class MasterDataForm(
        val name: String,
        val code: String,
        val start: String,
        val end: String,
        val term: String,
        val number: String,
        val departmentId: String?,
        val yearId: String?,
        val programId: String?,
        val cohortId: String?,
        val semesterId: String?
    )

    @Composable
    private fun Field(label: String, value: String, onValueChange: (String) -> Unit) {
        OutlinedTextField(value, onValueChange, label = { Text(label) }, singleLine = true)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun <T> Choice(label: String, selected: String?, options: List<T>, onSelected: (T) -> Unit) {
        var expanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = selected ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text(label) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier.menuAnchor()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    val display = when (option) {
                        is DepartmentDto -> option.name
                        is AcademicYearDto -> option.name
                        is ProgramDto -> "${option.name} · ${option.departmentName}"
                        is CohortDto -> "${option.programName} · ${option.startYear}"
                        is SemesterDto -> "${option.academicYearName} · ${option.termName}"
                        else -> option.toString()
                    }
                    DropdownMenuItem(text = { Text(display) }, onClick = { onSelected(option); expanded = false })
                }
            }
    }
}
