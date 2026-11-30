package com.campusone.app.feature.auth.domain

import com.campusone.app.core.common.Resource

data class CollegeOption(
    val code: String,
    val name: String
)

sealed class AuthVerificationResult {
    data object Verified : AuthVerificationResult()
    data object PendingVerification : AuthVerificationResult()
}

interface AuthRepository {
    suspend fun getColleges(): Resource<List<CollegeOption>>
    suspend fun login(email: String, password: String, collegeCode: String, enrollmentNumber: String): Resource<Unit>
    suspend fun requestPasswordReset(email: String, collegeCode: String): Resource<Unit>
    suspend fun verifyPasswordReset(email: String, collegeCode: String, otp: String): Resource<String>
    suspend fun completePasswordReset(
        email: String,
        collegeCode: String,
        resetToken: String,
        newPassword: String
    ): Resource<Unit>
    suspend fun requestOtp(email: String, collegeCode: String): Resource<Unit>
    suspend fun verifyOtp(email: String, otp: String, collegeCode: String): Resource<AuthVerificationResult>
    suspend fun logout()
    fun isLoggedIn(): Boolean
}
