package com.campusone.app.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.EmailValidator
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.auth.domain.AuthRepository
import com.campusone.app.feature.auth.domain.CollegeOption
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    private val _enrollmentNumber = MutableStateFlow("")
    val enrollmentNumber = _enrollmentNumber.asStateFlow()

    private val _collegeCode = MutableStateFlow("")
    val collegeCode = _collegeCode.asStateFlow()

    private val _colleges = MutableStateFlow<List<CollegeOption>>(emptyList())
    val colleges = _colleges.asStateFlow()

    private val _isCollegeLoading = MutableStateFlow(false)
    val isCollegeLoading = _isCollegeLoading.asStateFlow()

    private val _collegeError = MutableStateFlow<String?>(null)
    val collegeError = _collegeError.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _loginEvent = MutableSharedFlow<LoginEvent>(replay = 1)
    val loginEvent = _loginEvent.asSharedFlow()

    init {
        loadColleges()
    }

    fun onEmailChange(value: String) { _email.value = value }
    fun onPasswordChange(value: String) { _password.value = value }
    fun onEnrollmentNumberChange(value: String) { _enrollmentNumber.value = value }
    fun onCollegeCodeChange(value: String) { _collegeCode.value = value }

    fun loadColleges() {
        viewModelScope.launch {
            _isCollegeLoading.value = true
            _collegeError.value = null
            when (val result = repository.getColleges()) {
                is Resource.Success -> {
                    _colleges.value = result.data ?: emptyList()
                    _collegeError.value = null
                }
                is Resource.Error -> {
                    val errorMsg = result.message ?: "Unable to load colleges."
                    _collegeError.value = errorMsg
                    _loginEvent.emit(LoginEvent.Error(errorMsg))
                }
                is Resource.Loading -> Unit
            }
            _isCollegeLoading.value = false
        }
    }

    fun login() {
        val trimmedEmail = _email.value.trim()
        val trimmedCollegeCode = _collegeCode.value.trim()

        if (trimmedEmail.isEmpty() || !EmailValidator.isValid(trimmedEmail)) {
            viewModelScope.launch { _loginEvent.emit(LoginEvent.Error("Enter a valid email address.")) }
            return
        }

        if (_password.value.isBlank()) {
            viewModelScope.launch { _loginEvent.emit(LoginEvent.Error("Enter your password.")) }
            return
        }

        if (trimmedCollegeCode.isEmpty()) {
            viewModelScope.launch { _loginEvent.emit(LoginEvent.Error("Select your college.")) }
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            when (
                val result = repository.login(
                    trimmedEmail,
                    _password.value,
                    trimmedCollegeCode,
                    _enrollmentNumber.value
                )
            ) {
                is Resource.Success -> {
                    _password.value = ""
                    _loginEvent.emit(LoginEvent.Success)
                }
                is Resource.Error -> _loginEvent.emit(LoginEvent.Error(result.message ?: "Unable to sign in."))
                is Resource.Loading -> Unit
            }
            _isLoading.value = false
        }
    }

    sealed class LoginEvent {
        data object Success : LoginEvent()
        data class Error(val message: String) : LoginEvent()
    }
}
