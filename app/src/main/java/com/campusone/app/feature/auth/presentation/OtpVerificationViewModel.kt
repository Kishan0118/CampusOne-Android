package com.campusone.app.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.auth.domain.AuthRepository
import com.campusone.app.feature.auth.domain.AuthVerificationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OtpVerificationViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _otp = MutableStateFlow("")
    val otp = _otp.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _countdown = MutableStateFlow(0)
    val countdown = _countdown.asStateFlow()

    private val _event = MutableSharedFlow<OtpVerificationEvent>(replay = 1)
    val event = _event.asSharedFlow()

    fun onOtpChange(value: String) {
        if (value.length <= 6 && value.all { it.isDigit() }) {
            _otp.value = value
        }
    }

    fun verifyOtp(email: String, collegeCode: String) {
        val trimmedEmail = email.trim()
        val trimmedCollegeCode = collegeCode.trim()
        val otpCode = _otp.value.trim()

        if (trimmedEmail.isEmpty() || trimmedCollegeCode.isEmpty()) {
            viewModelScope.launch { _event.emit(OtpVerificationEvent.Error("Session expired. Please sign in again.")) }
            return
        }

        if (otpCode.length != 6) {
            viewModelScope.launch { _event.emit(OtpVerificationEvent.Error("Enter the 6-digit verification code.")) }
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.verifyOtp(trimmedEmail, otpCode, trimmedCollegeCode) ?: Resource.Error("Verification failed")) {
                is Resource.Success -> when (result.data) {
                    is AuthVerificationResult.Verified -> _event.emit(OtpVerificationEvent.Success)
                    is AuthVerificationResult.PendingVerification -> _event.emit(OtpVerificationEvent.PendingVerification)
                    null -> _event.emit(OtpVerificationEvent.Success)
                }
                is Resource.Error -> _event.emit(OtpVerificationEvent.Error(result.message ?: "Verification failed"))
                is Resource.Loading -> Unit
            }
            _isLoading.value = false
        }
    }

    fun resendOtp(email: String, collegeCode: String) {
        val trimmedEmail = email.trim()
        val trimmedCollegeCode = collegeCode.trim()
        if (trimmedEmail.isEmpty() || trimmedCollegeCode.isEmpty()) {
            viewModelScope.launch { _event.emit(OtpVerificationEvent.Error("Session expired. Please sign in again.")) }
            return
        }

        if (_countdown.value > 0) return

        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.requestOtp(trimmedEmail, trimmedCollegeCode) ?: Resource.Error("Unable to resend code")) {
                is Resource.Success -> {
                    _otp.value = ""
                    _event.emit(OtpVerificationEvent.CodeResent)
                    startCooldown()
                }
                is Resource.Error -> _event.emit(OtpVerificationEvent.Error(result.message ?: "Unable to resend code"))
                is Resource.Loading -> Unit
            }
            _isLoading.value = false
        }
    }

    private fun startCooldown() {
        viewModelScope.launch {
            _countdown.value = 30
            while (_countdown.value > 0) {
                delay(1000)
                _countdown.value -= 1
            }
        }
    }

    sealed class OtpVerificationEvent {
        object Success : OtpVerificationEvent()
        object PendingVerification : OtpVerificationEvent()
        object CodeResent : OtpVerificationEvent()
        data class Error(val message: String) : OtpVerificationEvent()
    }
}
