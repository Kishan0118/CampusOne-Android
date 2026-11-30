package com.campusone.app.feature.admin.masterdata.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.masterdata.data.*
import com.campusone.app.feature.admin.masterdata.domain.*
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.format.DateTimeParseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminMasterDataUiState(
    val data: MasterDataSnapshot = MasterDataSnapshot(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
    val type: MasterDataType = MasterDataType.DEPARTMENT,
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
    val success: String? = null,
    val createSucceeded: Boolean = false
)

@HiltViewModel
class AdminMasterDataViewModel @Inject constructor(
    private val repository: AdminMasterDataRepository
) : ViewModel() {
    private val _state = MutableStateFlow(AdminMasterDataUiState())
    val state = _state.asStateFlow()

    init { load() }

    fun selectType(type: MasterDataType) = _state.update { it.copy(type = type, error = null, success = null) }
    fun prepareCreate() = _state.update { it.copy(error = null, success = null, createSucceeded = false) }
    fun acknowledgeCreateSuccess() = _state.update { it.copy(createSucceeded = false) }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repository.load()) {
                is Resource.Success -> {
                    val data = result.data
                    if (data == null) {
                        _state.update { it.copy(loading = false, error = "Master data response was empty") }
                    } else {
                        _state.update { it.copy(loading = false, data = data, error = null) }
                    }
                }
                is Resource.Error -> _state.update { it.copy(loading = false, error = result.message ?: "Failed to load master data") }
                is Resource.Loading -> _state.update { it.copy(loading = false) }
            }
        }
    }

    fun createDepartment(name: String, code: String?) {
        if (!validateRequired("Department name" to name)) return
        save("Department") { repository.createDepartment(DepartmentRequest(name.trim(), code.cleanOrNull())) }
    }

    fun createProgram(name: String, code: String?, departmentId: String?, duration: String) {
        if (!validateRequired("Program name" to name, "Department" to departmentId) ||
            !validatePositiveInteger("Duration in semesters" to duration)
        ) return
        save("Program") {
            repository.createProgram(ProgramRequest(name.trim(), code.cleanOrNull(), departmentId.orEmpty().trim(), duration.trim().toInt()))
        }
    }

    fun createAcademicYear(name: String, start: String, end: String) {
        if (!validateRequired("Academic year name" to name, "Start date" to start, "End date" to end) ||
            !validateDateRange(start, end)
        ) return
        save("Academic year") {
            repository.createAcademicYear(AcademicYearRequest(name.trim(), start.trim(), end.trim()))
        }
    }

    fun createSemester(yearId: String?, number: String, term: String, start: String, end: String) {
        if (!validateRequired("Academic year" to yearId, "Term name" to term, "Start date" to start, "End date" to end) ||
            !validatePositiveInteger("Semester number" to number) ||
            !validateDateRange(start, end)
        ) return
        save("Semester") {
            repository.createSemester(
                SemesterRequest(yearId.orEmpty().trim(), number.trim().toInt(), term.trim(), start.trim(), end.trim())
            )
        }
    }

    fun createCohort(programId: String?, start: String, end: String) {
        if (!validateRequired("Program" to programId, "Start year" to start, "Expected end year" to end) ||
            !validatePositiveInteger("Start year" to start) ||
            !validatePositiveInteger("Expected end year" to end)
        ) return
        if (end.trim().toInt() < start.trim().toInt()) {
            validationError("Expected end year must be the same as or later than the start year")
            return
        }
        save("Cohort") {
            repository.createCohort(CohortRequest(programId.orEmpty().trim(), start.trim().toInt(), end.trim().toInt()))
        }
    }

    fun createSection(cohortId: String?, semesterId: String?, name: String) {
        if (!validateRequired("Cohort" to cohortId, "Current semester" to semesterId, "Section name" to name)) return
        save("Section") {
            repository.createSection(SectionRequest(cohortId.orEmpty().trim(), semesterId.orEmpty().trim(), name.trim()))
        }
    }

    fun setActive(type: MasterDataType, id: String, active: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null, success = null) }
            when (val result = repository.setActive(type, id, active)) {
                is Resource.Success -> {
                    _state.update { it.copy(saving = false, success = if (active) "Activated" else "Deactivated") }
                    load()
                }
                is Resource.Error -> _state.update { it.copy(saving = false, error = result.message ?: "Status update failed") }
                is Resource.Loading -> Unit
            }
        }
    }

    private fun save(label: String, operation: suspend () -> Resource<*>) {
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null, success = null, createSucceeded = false) }
            try {
                when (val result = operation()) {
                    is Resource.Success -> {
                        _state.update { it.copy(saving = false, success = "$label created", createSucceeded = true) }
                        load()
                    }
                    is Resource.Error -> _state.update { it.copy(saving = false, error = result.message ?: "Request failed") }
                    is Resource.Loading -> _state.update { it.copy(saving = false) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(saving = false, error = e.message ?: "Request failed") }
            }
        }
    }

    private fun validateRequired(vararg fields: Pair<String, String?>): Boolean {
        val missing = fields.firstOrNull { it.second.isNullOrBlank() }
        if (missing != null) {
            validationError("${missing.first} is required")
            return false
        }
        return true
    }

    private fun validatePositiveInteger(vararg fields: Pair<String, String>): Boolean {
        for ((label, value) in fields) {
            val number = value.trim().toIntOrNull()
            if (number == null || number <= 0) {
                validationError("$label must be a positive whole number")
                return false
            }
        }
        return true
    }

    private fun validateDateRange(start: String, end: String): Boolean {
        val startDate = try {
            LocalDate.parse(start.trim())
        } catch (_: DateTimeParseException) {
            validationError("Enter the start date in YYYY-MM-DD format")
            return false
        }
        val endDate = try {
            LocalDate.parse(end.trim())
        } catch (_: DateTimeParseException) {
            validationError("Enter the end date in YYYY-MM-DD format")
            return false
        }
        if (endDate.isBefore(startDate)) {
            validationError("End date must be on or after the start date")
            return false
        }
        return true
    }

    private fun validationError(message: String) {
        _state.update { it.copy(error = message, success = null, createSucceeded = false) }
    }

    private fun String?.cleanOrNull() = this?.trim()?.takeIf { it.isNotEmpty() }
}
