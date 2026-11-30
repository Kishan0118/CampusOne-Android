package com.campusone.app.feature.admin.users.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.EmailValidator
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.users.data.AdminUserProvisioningOptionsDto
import com.campusone.app.feature.admin.users.data.CreateStudentRequestDto
import com.campusone.app.feature.admin.users.data.CreateTeacherRequestDto
import com.campusone.app.feature.admin.users.data.DepartmentOptionDto
import com.campusone.app.feature.admin.users.data.ProvisionedUserResponseDto
import com.campusone.app.feature.admin.users.data.SectionOptionDto
import com.campusone.app.feature.admin.users.domain.AdminUserProvisioningRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import javax.inject.Inject

enum class ProvisioningRole {
    TEACHER,
    STUDENT
}

data class AdminUserProvisioningUiState(
    val role: ProvisioningRole = ProvisioningRole.TEACHER,
    val fullName: String = "",
    val email: String = "",
    val employeeId: String = "",
    val enrollmentNumber: String = "",
    val departments: List<DepartmentOptionDto> = emptyList(),
    val sections: List<SectionOptionDto> = emptyList(),
    val selectedDepartment: DepartmentOptionDto? = null,
    val selectedSection: SectionOptionDto? = null,
    val loadingOptions: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
    val createdUser: ProvisionedUserResponseDto? = null
)

@HiltViewModel
class AdminUserProvisioningViewModel @Inject constructor(
    private val repository: AdminUserProvisioningRepository
) : ViewModel() {

    private val submitMutex = Mutex()
    private val _state = MutableStateFlow(AdminUserProvisioningUiState())
    val state = _state.asStateFlow()

    init {
        loadOptions()
    }

    fun selectRole(role: ProvisioningRole) {
        _state.update { it.copy(role = role, error = null, createdUser = null) }
    }

    fun updateFullName(value: String) = _state.update { it.copy(fullName = value, error = null) }
    fun updateEmail(value: String) = _state.update { it.copy(email = value, error = null) }
    fun updateEmployeeId(value: String) = _state.update { it.copy(employeeId = value, error = null) }
    fun updateEnrollmentNumber(value: String) = _state.update { it.copy(enrollmentNumber = value, error = null) }
    fun selectDepartment(value: DepartmentOptionDto) = _state.update { it.copy(selectedDepartment = value, error = null) }
    fun selectSection(value: SectionOptionDto) = _state.update { it.copy(selectedSection = value, error = null) }

    fun loadOptions() {
        viewModelScope.launch {
            _state.update { it.copy(loadingOptions = true, error = null) }
            when (val result = repository.getOptions()) {
                is Resource.Success -> result.data?.let(::applyOptions) ?: _state.update {
                    it.copy(loadingOptions = false, error = "Options response was empty")
                }
                is Resource.Error -> _state.update {
                    it.copy(loadingOptions = false, error = result.message ?: "Failed to load options")
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun submit() {
        viewModelScope.launch {
            if (!submitMutex.tryLock()) return@launch
            try {
                val current = _state.value
                val validation = validate(current)
                if (validation != null) {
                    _state.update { it.copy(error = validation) }
                    return@launch
                }
                _state.update { it.copy(saving = true, error = null, createdUser = null) }
                val result = when (current.role) {
                    ProvisioningRole.TEACHER -> repository.createTeacher(
                        CreateTeacherRequestDto(
                            current.fullName.trim(),
                            current.email.trim(),
                            current.employeeId.trim(),
                            current.selectedDepartment!!.id
                        )
                    )
                    ProvisioningRole.STUDENT -> repository.createStudent(
                        CreateStudentRequestDto(
                            current.fullName.trim(),
                            current.email.trim(),
                            current.enrollmentNumber.trim(),
                            current.selectedSection!!.id
                        )
                    )
                }
                when (result) {
                    is Resource.Success -> _state.update {
                        it.copy(
                            saving = false,
                            fullName = "",
                            email = "",
                            employeeId = "",
                            enrollmentNumber = "",
                            createdUser = result.data,
                            error = null
                        )
                    }
                    is Resource.Error -> _state.update {
                        it.copy(saving = false, error = result.message ?: "Provisioning failed")
                    }
                    is Resource.Loading -> _state.update { it.copy(saving = false) }
                }
            } finally {
                submitMutex.unlock()
            }
        }
    }

    private fun applyOptions(options: AdminUserProvisioningOptionsDto) {
        _state.update {
            it.copy(
                loadingOptions = false,
                departments = options.departments,
                sections = options.sections,
                selectedDepartment = it.selectedDepartment?.let { selected ->
                    options.departments.firstOrNull { option -> option.id == selected.id }
                },
                selectedSection = it.selectedSection?.let { selected ->
                    options.sections.firstOrNull { option -> option.id == selected.id }
                }
            )
        }
    }

    private fun validate(state: AdminUserProvisioningUiState): String? {
        if (state.fullName.isBlank()) return "Enter the person's full name"
        if (!EmailValidator.isValid(state.email)) return "Enter a valid email"
        return when (state.role) {
            ProvisioningRole.TEACHER -> when {
                state.employeeId.isBlank() -> "Enter an employee ID"
                state.selectedDepartment == null -> "Select a department"
                else -> null
            }
            ProvisioningRole.STUDENT -> when {
                state.enrollmentNumber.isBlank() -> "Enter an enrollment number"
                state.selectedSection == null -> "Select a section"
                else -> null
            }
        }
    }
}
