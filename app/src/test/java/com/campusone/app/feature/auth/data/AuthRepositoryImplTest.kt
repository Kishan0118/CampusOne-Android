package com.campusone.app.feature.auth.data

import com.campusone.app.core.common.Resource
import com.campusone.app.core.security.TokenManager
import com.campusone.app.feature.auth.domain.AuthVerificationResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class AuthRepositoryImplTest {

    private val api = mockk<AuthApiService>()
    private val tokenManager = mockk<TokenManager>(relaxed = true)
    private val repository = AuthRepositoryImpl(api, tokenManager)

    @Test
    fun `requesting otp does not store college code as college id`() = runTest {
        coEvery { api.requestOtp(any()) } returns OtpResponseDto("Code sent")

        val result = repository.requestOtp("admin@example.com", "campus")

        assertTrue(result is Resource.Success)
        verify(exactly = 0) { tokenManager.saveCollegeId(any()) }
    }

    @Test
    fun `password login stores tokens and resolved college id`() = runTest {
        val collegeId = "d2719bd1-703d-4454-b39c-49c2c6b4672e"
        coEvery { api.login(any()) } returns LoginResponseDto(
            accessToken = "access-token",
            refreshToken = "refresh-token",
            collegeId = collegeId
        )

        val result = repository.login(
            "student@example.com",
            "password",
            "campus",
            " ENR-42 "
        )

        assertTrue(result is Resource.Success)
        coVerify {
            api.login(
                LoginRequestDto(
                    email = "student@example.com",
                    password = "password",
                    collegeId = null,
                    collegeCode = "campus",
                    enrollmentNumber = "ENR-42"
                )
            )
        }
        verify { tokenManager.saveTokens("access-token", "refresh-token") }
        verify { tokenManager.saveCollegeId(collegeId) }
    }

    @Test
    fun `password login does not persist incomplete response`() = runTest {
        coEvery { api.login(any()) } returns LoginResponseDto(
            accessToken = "access-token",
            refreshToken = "refresh-token"
        )

        val result = repository.login("staff@example.com", "password", "campus", "")

        assertTrue(result is Resource.Error)
        verify(exactly = 0) { tokenManager.saveTokens(any(), any()) }
    }

    @Test
    fun `password login explains student enrollment requirement after unauthorized response`() = runTest {
        coEvery { api.login(any()) } throws HttpException(
            Response.error<LoginResponseDto>(
                401,
                "unauthorized".toResponseBody()
            )
        )

        val result = repository.login("student@example.com", "password", "campus", "")

        assertTrue(result is Resource.Error)
        assertEquals(
            "Sign-in failed. Check your email, password, selected college, and student enrollment number.",
            result.message
        )
    }

    @Test
    fun `password reset reports when no account matches the email`() = runTest {
        coEvery { api.requestPasswordReset(any()) } throws HttpException(
            Response.error<PasswordResetRequestResponseDto>(
                404,
                "not found".toResponseBody()
            )
        )

        val result = repository.requestPasswordReset("missing@example.com", "campus")

        assertTrue(result is Resource.Error)
        assertEquals(
            "No account was found for this email in the selected college. Check the email address and try again.",
            result.message
        )
    }

    @Test
    fun `password reset explains when email delivery is unavailable`() = runTest {
        coEvery { api.requestPasswordReset(any()) } throws HttpException(
            Response.error<PasswordResetRequestResponseDto>(
                503,
                "email unavailable".toResponseBody()
            )
        )

        val result = repository.requestPasswordReset("student@example.com", "campus")

        assertTrue(result is Resource.Error)
        assertEquals(
            "The email service is temporarily unavailable. Please try again later or contact your college administrator.",
            result.message
        )
    }

    @Test
    fun `verified otp stores tokens after a single verification request`() = runTest {
        val collegeId = "d2719bd1-703d-4454-b39c-49c2c6b4672e"
        coEvery { api.verifyOtp(any()) } returns LoginResponseDto(
            accessToken = "access-token",
            refreshToken = "refresh-token",
            status = "verified",
            collegeId = collegeId
        )

        val result = repository.verifyOtp("admin@example.com", "123456", "campus")

        assertTrue(result is Resource.Success)
        assertEquals(AuthVerificationResult.Verified, result.data)
        coVerify(exactly = 1) {
            api.verifyOtp(OtpVerificationRequestDto("admin@example.com", "123456", "campus"))
        }
        verify { tokenManager.saveTokens("access-token", "refresh-token") }
        verify { tokenManager.saveCollegeId(collegeId) }
    }

    @Test
    fun `verified otp rejects non uuid college identifier without storing tokens`() = runTest {
        coEvery { api.verifyOtp(any()) } returns LoginResponseDto(
            accessToken = "access-token",
            refreshToken = "refresh-token",
            status = "verified",
            collegeId = "campus"
        )

        val result = repository.verifyOtp("admin@example.com", "123456", "campus")

        assertTrue(result is Resource.Error)
        assertEquals("Verification response contained an invalid college identifier.", result.message)
        verify(exactly = 0) { tokenManager.saveTokens(any(), any()) }
        verify(exactly = 0) { tokenManager.saveCollegeId(any()) }
    }

    @Test
    fun `pending verification status does not require or store tokens`() = runTest {
        coEvery { api.verifyOtp(any()) } returns LoginResponseDto(status = "pending_verification")

        val result = repository.verifyOtp("student@example.com", "123456", "campus")

        assertTrue(result is Resource.Success)
        assertEquals(AuthVerificationResult.PendingVerification, result.data)
        coVerify(exactly = 1) { api.verifyOtp(any()) }
        verify(exactly = 0) { tokenManager.saveTokens(any(), any()) }
    }
}
