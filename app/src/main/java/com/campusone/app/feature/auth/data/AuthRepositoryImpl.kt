package com.campusone.app.feature.auth.data

import com.campusone.app.core.common.Resource
import com.campusone.app.core.security.TokenManager
import com.campusone.app.feature.auth.domain.AuthRepository
import com.campusone.app.feature.auth.domain.AuthVerificationResult
import com.campusone.app.feature.auth.domain.CollegeOption
import java.util.logging.Logger
import javax.inject.Inject
import retrofit2.HttpException

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApiService,
    private val tokenManager: TokenManager
) : AuthRepository {
    private val logger = Logger.getLogger(AuthRepositoryImpl::class.java.name)

    override suspend fun getColleges(): Resource<List<CollegeOption>> {
        return try {
            val colleges = api.getColleges().map { it.toDomain() }
            Resource.Success(colleges)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unable to load colleges")
        }
    }

    override suspend fun login(
        email: String,
        password: String,
        collegeCode: String,
        enrollmentNumber: String
    ): Resource<Unit> {
        return try {
            val response = api.login(
                LoginRequestDto(
                    email = email.trim(),
                    password = password,
                    collegeCode = collegeCode.trim(),
                    enrollmentNumber = enrollmentNumber.trim().ifEmpty { null }
                )
            )
            val collegeId = response.collegeId
                ?: return Resource.Error("Sign-in response was incomplete.")
            val normalizedCollegeId = try {
                java.util.UUID.fromString(collegeId).toString()
            } catch (_: IllegalArgumentException) {
                return Resource.Error("Sign-in response contained an invalid college identifier.")
            }
            val accessToken = response.accessToken
                ?: return Resource.Error("Sign-in response was incomplete.")
            val refreshToken = response.refreshToken
                ?: return Resource.Error("Sign-in response was incomplete.")
            tokenManager.saveTokens(accessToken, refreshToken)
            tokenManager.saveCollegeId(normalizedCollegeId)
            Resource.Success(Unit)
        } catch (e: HttpException) {
            Resource.Error(
                when (e.code()) {
                    401 -> "Sign-in failed. Check your email, password, selected college, and student enrollment number."
                    else -> e.message() ?: "Unable to sign in"
                }
            )
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unable to sign in")
        }
    }

    override suspend fun requestPasswordReset(email: String, collegeCode: String): Resource<Unit> {
        return try {
            api.requestPasswordReset(PasswordResetRequestDto(email.trim(), collegeCode.trim()))
            Resource.Success(Unit)
        } catch (e: HttpException) {
            Resource.Error(
                when (e.code()) {
                    404 -> "No account was found for this email in the selected college. Check the email address and try again."
                    429 -> "A reset code was sent recently. Please wait before requesting another."
                    503 -> "The email service is temporarily unavailable. Please try again later or contact your college administrator."
                    else -> "Unable to send a password reset code. Please try again."
                }
            )
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unable to send a password reset code.")
        }
    }

    override suspend fun verifyPasswordReset(
        email: String,
        collegeCode: String,
        otp: String
    ): Resource<String> {
        return try {
            val response = api.verifyPasswordReset(
                PasswordResetVerifyDto(email.trim(), collegeCode.trim(), otp.trim())
            )
            Resource.Success(response.resetToken)
        } catch (e: HttpException) {
            Resource.Error(
                when (e.code()) {
                    401 -> "That code is incorrect or expired. Check it and try again."
                    429 -> "Too many attempts. Request a new code and try again."
                    else -> "Unable to verify the code. Please try again."
                }
            )
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unable to verify the code.")
        }
    }

    override suspend fun completePasswordReset(
        email: String,
        collegeCode: String,
        resetToken: String,
        newPassword: String
    ): Resource<Unit> {
        return try {
            api.completePasswordReset(
                PasswordResetCompleteDto(email.trim(), collegeCode.trim(), resetToken, newPassword)
            )
            Resource.Success(Unit)
        } catch (e: HttpException) {
            Resource.Error(
                when (e.code()) {
                    401 -> "Your reset session expired. Request a new code and try again."
                    400 -> "The new password does not meet the security requirements or is too long."
                    else -> "Unable to update your password. Please try again."
                }
            )
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unable to update your password.")
        }
    }

    override suspend fun requestOtp(email: String, collegeCode: String): Resource<Unit> {
        return try {
            api.requestOtp(OtpRequestDto(email.trim(), collegeCode.trim()))
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unable to send verification code")
        }
    }

    override suspend fun verifyOtp(email: String, otp: String, collegeCode: String): Resource<AuthVerificationResult> {
        return try {
            val response = api.verifyOtp(OtpVerificationRequestDto(email.trim(), otp.trim(), collegeCode.trim()))
            when (response.status?.lowercase()) {
                "pending_verification", "pending", "pending_verification_required" ->
                    Resource.Success(AuthVerificationResult.PendingVerification)
                else -> {
                    val collegeId = response.collegeId
                        ?: return Resource.Error("Verification response was incomplete.")
                    val normalizedCollegeId = try {
                        java.util.UUID.fromString(collegeId).toString()
                    } catch (_: IllegalArgumentException) {
                        return Resource.Error("Verification response contained an invalid college identifier.")
                    }
                    val accessToken = response.accessToken
                        ?: return Resource.Error("Verification response was incomplete.")
                    val refreshToken = response.refreshToken
                        ?: return Resource.Error("Verification response was incomplete.")
                    tokenManager.saveTokens(accessToken, refreshToken)
                    tokenManager.saveCollegeId(normalizedCollegeId)
                    logger.info("OTP verification succeeded; access and refresh tokens persisted")
                    Resource.Success(AuthVerificationResult.Verified)
                }
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unable to verify verification code")
        }
    }

    override suspend fun logout() {
        tokenManager.clearTokens()
    }

    override fun isLoggedIn(): Boolean {
        return tokenManager.getAccessToken() != null && tokenManager.getRefreshToken() != null
    }
}
