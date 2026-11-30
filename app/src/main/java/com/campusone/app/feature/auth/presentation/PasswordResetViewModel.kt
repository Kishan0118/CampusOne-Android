package com.campusone.app.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.auth.domain.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PasswordResetViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {
    private val _stage = MutableStateFlow(Stage.REQUEST_CODE)
    val stage = _stage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _resetToken = MutableStateFlow<String?>(null)
    val resetToken = _resetToken.asStateFlow()

    fun requestCode(email: String, collegeCode: String) {
        if (email.isBlank() || collegeCode.isBlank()) {
            _error.value = "Go back and enter your email and select your college first."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            when (val result = repository.requestPasswordReset(email, collegeCode)) {
                is Resource.Success -> _stage.value = Stage.VERIFY_CODE
                is Resource.Error -> _error.value = result.message ?: "Unable to send a reset code."
                is Resource.Loading -> Unit
            }
            _isLoading.value = false
        }
    }

    fun verifyCode(email: String, collegeCode: String, otp: String) {
        if (otp.length != 6 || otp.any { !it.isDigit() }) {
            _error.value = "Enter the six-digit code from your email."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            when (val result = repository.verifyPasswordReset(email, collegeCode, otp)) {
                is Resource.Success -> {
                    _resetToken.value = result.data
                    _stage.value = Stage.CHOOSE_PASSWORD
                }
                is Resource.Error -> _error.value = result.message ?: "Unable to verify the code."
                is Resource.Loading -> Unit
            }
            _isLoading.value = false
        }
    }

    fun completeReset(
        email: String,
        collegeCode: String,
        password: String,
        confirmation: String
    ) {
        if (password.length < 10) {
            _error.value = "Use at least 10 characters for your new password."
            return
        }
        if (password.toByteArray(Charsets.UTF_8).size > 72) {
            _error.value = "Your password is too long. Use no more than 72 UTF-8 bytes."
            return
        }
        if (password != confirmation) {
            _error.value = "The passwords do not match."
            return
        }
        val token = _resetToken.value
        if (token.isNullOrBlank()) {
            _error.value = "Your reset session is missing. Request a new code."
            _stage.value = Stage.REQUEST_CODE
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            when (val result = repository.completePasswordReset(email, collegeCode, token, password)) {
                is Resource.Success -> {
                    _resetToken.value = null
                    _stage.value = Stage.COMPLETE
                }
                is Resource.Error -> _error.value = result.message ?: "Unable to update your password."
                is Resource.Loading -> Unit
            }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }

    enum class Stage {
        REQUEST_CODE,
        VERIFY_CODE,
        CHOOSE_PASSWORD,
        COMPLETE
    }
}
