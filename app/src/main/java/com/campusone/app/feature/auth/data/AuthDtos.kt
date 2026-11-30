package com.campusone.app.feature.auth.data

import com.campusone.app.feature.auth.domain.AuthVerificationResult
import com.campusone.app.feature.auth.domain.CollegeOption
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
    val collegeId: String? = null,
    val collegeCode: String,
    val enrollmentNumber: String?
)

@Serializable
data class CollegeOptionDto(
    val code: String,
    val name: String
) {
    fun toDomain(): CollegeOption = CollegeOption(code = code, name = name)
}

@Serializable
data class OtpRequestDto(
    val email: String,
    val collegeCode: String
)

@Serializable
data class OtpVerificationRequestDto(
    val email: String,
    val otp: String,
    val collegeCode: String
)

@Serializable
data class LoginResponseDto(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val status: String? = null,
    val collegeId: String? = null
)

@Serializable
data class OtpResponseDto(
    val message: String
)

@Serializable
data class RefreshRequestDto(
    val refreshToken: String,
    val collegeId: String
)

@Serializable
data class PasswordResetRequestDto(
    val email: String,
    val collegeCode: String
)

@Serializable
data class PasswordResetRequestResponseDto(
    val message: String
)

@Serializable
data class PasswordResetVerifyDto(
    val email: String,
    val collegeCode: String,
    val otp: String
)

@Serializable
data class PasswordResetVerifyResponseDto(
    val resetToken: String
)

@Serializable
data class PasswordResetCompleteDto(
    val email: String,
    val collegeCode: String,
    val resetToken: String,
    val newPassword: String
)
