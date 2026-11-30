package com.campusone.app.feature.auth.presentation

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.auth.domain.AuthRepository
import com.campusone.app.feature.auth.domain.AuthVerificationResult
import com.campusone.app.feature.auth.domain.CollegeOption
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class AuthFlowViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `login viewmodel loads colleges on init`() = runTest {
        val repository = mockk<AuthRepository>(relaxed = true)
        val colleges = listOf(
            CollegeOption(code = "college-123", name = "Campus One"),
            CollegeOption(code = "college-456", name = "North Campus")
        )
        coEvery { repository.getColleges() } returns Resource.Success(colleges)

        val viewModel = LoginViewModel(repository)
        advanceUntilIdle()

        assertEquals(colleges, viewModel.colleges.value)
        assertEquals(false, viewModel.isLoading.value)
        assertEquals(false, viewModel.isCollegeLoading.value)
    }

    @Test
    fun `login viewmodel handles college loading error`() = runTest {
        val repository = mockk<AuthRepository>(relaxed = true)
        coEvery { repository.getColleges() } returns Resource.Error("Network error")

        val viewModel = LoginViewModel(repository)
        advanceUntilIdle()

        assertEquals("Network error", viewModel.collegeError.value)
        assertEquals(emptyList<CollegeOption>(), viewModel.colleges.value)
    }

    @Test
    fun `login failure event is emitted for invalid email`() = runTest {
        val repository = mockk<AuthRepository>(relaxed = true)
        coEvery { repository.getColleges() } returns Resource.Success(emptyList())
        val viewModel = LoginViewModel(repository)
        advanceUntilIdle()

        val eventDeferred = async { viewModel.loginEvent.first() }
        viewModel.onEmailChange("bad-email")
        viewModel.onCollegeCodeChange("college-123")
        viewModel.login()
        advanceUntilIdle()

        val event = eventDeferred.await()
        assertTrue(event is LoginViewModel.LoginEvent.Error)
        coVerify(exactly = 0) { repository.login(any(), any(), any(), any()) }
    }

    @Test
    fun `login success event is emitted when backend accepts credentials`() = runTest {
        val repository = mockk<AuthRepository>(relaxed = true)
        coEvery { repository.getColleges() } returns Resource.Success(emptyList())
        coEvery {
            repository.login("student@example.com", "password", "college-123", "ENR-42")
        } returns Resource.Success(Unit)
        val viewModel = LoginViewModel(repository)
        advanceUntilIdle()

        val eventDeferred = async { viewModel.loginEvent.first() }
        viewModel.onEmailChange("student@example.com")
        viewModel.onPasswordChange("password")
        viewModel.onEnrollmentNumberChange("ENR-42")
        viewModel.onCollegeCodeChange("college-123")
        viewModel.login()
        advanceUntilIdle()

        val event = eventDeferred.await()
        assertTrue(event is LoginViewModel.LoginEvent.Success)
        coVerify(exactly = 1) {
            repository.login("student@example.com", "password", "college-123", "ENR-42")
        }
    }

    @Test
    fun `otp verification success emits success event`() = runTest {
        val repository = mockk<AuthRepository>(relaxed = true)
        coEvery { repository.verifyOtp("student@example.com", "123456", "college-123") } returns Resource.Success(AuthVerificationResult.Verified)
        val viewModel = OtpVerificationViewModel(repository)

        val eventDeferred = async { viewModel.event.first() }
        viewModel.onOtpChange("123456")
        viewModel.verifyOtp("student@example.com", "college-123")
        advanceUntilIdle()

        val event = eventDeferred.await()
        assertTrue(event is OtpVerificationViewModel.OtpVerificationEvent.Success)
    }

    @Test
    fun `otp verification failure emits error event`() = runTest {
        val repository = mockk<AuthRepository>(relaxed = true)
        coEvery { repository.verifyOtp("student@example.com", "000000", "college-123") } returns Resource.Error("Invalid or expired verification code")
        val viewModel = OtpVerificationViewModel(repository)

        val eventDeferred = async { viewModel.event.first() }
        viewModel.onOtpChange("000000")
        viewModel.verifyOtp("student@example.com", "college-123")
        advanceUntilIdle()

        val event = eventDeferred.await()
        assertTrue(event is OtpVerificationViewModel.OtpVerificationEvent.Error)
    }

    @Test
    fun `resend otp emits code resent event and clears otp input`() = runTest {
        val repository = mockk<AuthRepository>(relaxed = true)
        coEvery { repository.requestOtp("student@example.com", "college-123") } returns Resource.Success(Unit)
        val viewModel = OtpVerificationViewModel(repository)

        val eventDeferred = async { viewModel.event.first() }
        viewModel.onOtpChange("123456")
        viewModel.resendOtp("student@example.com", "college-123")
        advanceUntilIdle()

        val event = eventDeferred.await()
        assertTrue(event is OtpVerificationViewModel.OtpVerificationEvent.CodeResent)
        assertEquals("", viewModel.otp.value)
    }

    @Test
    fun `password reset verifies otp and completes password change`() = runTest {
        val repository = mockk<AuthRepository>(relaxed = true)
        coEvery { repository.requestPasswordReset("student@example.com", "college-123") } returns Resource.Success(Unit)
        coEvery {
            repository.verifyPasswordReset("student@example.com", "college-123", "123456")
        } returns Resource.Success("reset-token")
        coEvery {
            repository.completePasswordReset(
                "student@example.com",
                "college-123",
                "reset-token",
                "strong-password-1"
            )
        } returns Resource.Success(Unit)
        val viewModel = PasswordResetViewModel(repository)

        viewModel.requestCode("student@example.com", "college-123")
        advanceUntilIdle()
        assertEquals(PasswordResetViewModel.Stage.VERIFY_CODE, viewModel.stage.value)

        viewModel.verifyCode("student@example.com", "college-123", "123456")
        advanceUntilIdle()
        assertEquals(PasswordResetViewModel.Stage.CHOOSE_PASSWORD, viewModel.stage.value)

        viewModel.completeReset(
            "student@example.com",
            "college-123",
            "strong-password-1",
            "strong-password-1"
        )
        advanceUntilIdle()

        assertEquals(PasswordResetViewModel.Stage.COMPLETE, viewModel.stage.value)
    }

    @Test
    fun `password reset rejects mismatched passwords before backend call`() = runTest {
        val repository = mockk<AuthRepository>(relaxed = true)
        val viewModel = PasswordResetViewModel(repository)

        viewModel.completeReset(
            "student@example.com",
            "college-123",
            "strong-password-1",
            "different-password"
        )

        assertEquals("The passwords do not match.", viewModel.error.value)
        coVerify(exactly = 0) { repository.completePasswordReset(any(), any(), any(), any()) }
    }

    class MainDispatcherRule : TestWatcher() {
        override fun starting(description: Description) {
            Dispatchers.setMain(StandardTestDispatcher())
        }

        override fun finished(description: Description) {
            Dispatchers.resetMain()
        }
    }
}
