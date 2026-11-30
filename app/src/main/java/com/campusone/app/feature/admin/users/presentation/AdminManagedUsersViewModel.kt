package com.campusone.app.feature.admin.users.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.users.data.ManagedUserDto
import com.campusone.app.feature.admin.users.data.UpdateUserStatusRequestDto
import com.campusone.app.feature.admin.users.domain.AdminUserProvisioningRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminManagedUsersUiState(
    val searchInput: String = "",
    val appliedSearch: String? = null,
    val role: String? = null,
    val active: Boolean? = null,
    val users: List<ManagedUserDto> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 0,
    val totalElements: Long = 0,
    val loading: Boolean = false,
    val selectedUserDetails: ManagedUserDto? = null,
    val loadingDetails: Boolean = false,
    val changingStatusFor: String? = null,
    val error: String? = null
)

@HiltViewModel
class AdminManagedUsersViewModel @Inject constructor(
    private val repository: AdminUserProvisioningRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AdminManagedUsersUiState())
    val state = _state.asStateFlow()
    private var loadJob: Job? = null
    private var detailsJob: Job? = null

    init {
        loadUsers()
    }

    fun updateSearchInput(value: String) = _state.update { it.copy(searchInput = value) }

    fun applySearch() {
        _state.update { it.copy(appliedSearch = it.searchInput.trim().takeIf(String::isNotEmpty), page = 0) }
        loadUsers()
    }

    fun selectRole(value: String?) {
        _state.update { it.copy(role = value, page = 0) }
        loadUsers()
    }

    fun selectActive(value: Boolean?) {
        _state.update { it.copy(active = value, page = 0) }
        loadUsers()
    }

    fun changePage(value: Int) {
        val current = _state.value
        if (value < 0 || value >= current.totalPages || current.loading) return
        _state.update { it.copy(page = value) }
        loadUsers()
    }

    fun loadUserDetails(userId: String) {
        detailsJob?.cancel()
        detailsJob = viewModelScope.launch {
            _state.update { it.copy(loadingDetails = true, selectedUserDetails = null, error = null) }
            when (val result = repository.getUser(userId)) {
                is Resource.Success -> _state.update {
                    it.copy(loadingDetails = false, selectedUserDetails = result.data)
                }
                is Resource.Error -> _state.update {
                    it.copy(loadingDetails = false, error = result.message ?: "Failed to load user details")
                }
                is Resource.Loading -> _state.update {
                    it.copy(loadingDetails = false, error = "User details did not load")
                }
            }
        }
    }

    fun clearUserDetails() {
        detailsJob?.cancel()
        _state.update { it.copy(selectedUserDetails = null, loadingDetails = false) }
    }

    fun loadUsers() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val current = _state.value
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repository.listUsers(
                current.appliedSearch,
                current.role,
                current.active,
                current.page
            )) {
                is Resource.Success -> {
                    val data = result.data
                    if (data == null) {
                        _state.update { it.copy(loading = false, error = "Users response was empty") }
                    } else {
                        _state.update {
                            it.copy(
                                users = data.users,
                                page = data.page,
                                totalPages = data.totalPages,
                                totalElements = data.totalElements,
                                loading = false,
                                error = null
                            )
                        }
                    }
                }
                is Resource.Error -> _state.update {
                    it.copy(loading = false, error = result.message ?: "Failed to load users")
                }
                is Resource.Loading -> _state.update {
                    it.copy(loading = false, error = "User loading did not complete")
                }
            }
        }
    }

    fun updateStatus(user: ManagedUserDto, active: Boolean) {
        if (_state.value.changingStatusFor != null) return
        viewModelScope.launch {
            _state.update { it.copy(changingStatusFor = user.id, error = null) }
            when (val result = repository.updateUserStatus(user.id, UpdateUserStatusRequestDto(active))) {
                is Resource.Success -> {
                    _state.update { it.copy(changingStatusFor = null) }
                    loadUsers()
                }
                is Resource.Error -> _state.update {
                    it.copy(
                        changingStatusFor = null,
                        error = result.message ?: "Failed to update user status"
                    )
                }
                is Resource.Loading -> _state.update {
                    it.copy(
                        changingStatusFor = null,
                        error = "User status update did not complete"
                    )
                }
            }
        }
    }
}
