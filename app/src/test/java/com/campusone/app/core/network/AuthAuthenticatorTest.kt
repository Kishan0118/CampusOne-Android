package com.campusone.app.core.network

import com.campusone.app.core.security.TokenManager
import com.campusone.app.feature.auth.data.AuthApiService
import com.campusone.app.feature.auth.data.LoginResponseDto
import com.campusone.app.feature.auth.data.RefreshRequestDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

class AuthAuthenticatorTest {
    @Test
    fun `interceptor attaches the current bearer token`() {
        val tokens = mockk<TokenManager>()
        val chain = mockk<Interceptor.Chain>()
        val request = Request.Builder().url("https://example.test/api/v1/classes").build()
        val response = mockk<Response>()
        every { tokens.getAccessToken() } returns "access-1"
        every { chain.request() } returns request
        every { chain.proceed(any()) } returns response

        AuthInterceptor(tokens).intercept(chain)

        verify {
            chain.proceed(match {
                it.header("Authorization") == "Bearer access-1"
            })
        }
    }

    @Test
    fun `interceptor does not attach tokens to login or refresh`() {
        val tokens = mockk<TokenManager>()
        val chain = mockk<Interceptor.Chain>()
        val response = mockk<Response>()
        every { tokens.getAccessToken() } returns "access-1"
        every { chain.request() } returnsMany listOf(
            Request.Builder().url("https://example.test/api/v1/auth/login").build(),
            Request.Builder().url("https://example.test/api/v1/auth/refresh").build()
        )
        every { chain.proceed(any()) } returns response

        val interceptor = AuthInterceptor(tokens)
        interceptor.intercept(chain)
        interceptor.intercept(chain)

        verify(exactly = 2) {
            chain.proceed(match { it.header("Authorization") == null })
        }
    }

    @Test
    fun `refreshes once and retries with rotated access token`() {
        val collegeId = "d2719bd1-703d-4454-b39c-49c2c6b4672e"
        val access = AtomicReference("expired")
        val refresh = AtomicReference("refresh-1")
        val tokens = mockk<TokenManager>()
        val api = mockk<AuthApiService>()
        stubTokens(tokens, access, refresh)
        every { tokens.getCollegeId() } returns collegeId
        coEvery { api.refresh(any()) } returns LoginResponseDto("access-2", "refresh-2")

        val result = AuthAuthenticator(tokens, api)
            .authenticate(null, unauthorized(request("expired")))

        assertEquals("Bearer access-2", result?.header("Authorization"))
        assertEquals("access-2", access.get())
        assertEquals("refresh-2", refresh.get())
        coVerify(exactly = 1) { api.refresh(RefreshRequestDto("refresh-1", collegeId)) }
    }

    @Test
    fun `concurrent failures share one refresh result`() {
        val access = AtomicReference("expired")
        val refresh = AtomicReference("refresh-1")
        val tokens = mockk<TokenManager>()
        val api = mockk<AuthApiService>()
        stubTokens(tokens, access, refresh)
        val refreshStarted = CountDownLatch(1)
        val releaseRefresh = CountDownLatch(1)
        val refreshCalls = AtomicInteger()
        coEvery { api.refresh(any()) } coAnswers {
            refreshCalls.incrementAndGet()
            refreshStarted.countDown()
            releaseRefresh.await()
            LoginResponseDto("access-2", "refresh-2")
        }

        val authenticator = AuthAuthenticator(tokens, api)
        val executor = Executors.newFixedThreadPool(2)
        try {
            val first = executor.submit<Request?> {
                authenticator.authenticate(null, unauthorized(request("expired")))
            }
            refreshStarted.await()
            val second = executor.submit<Request?> {
                authenticator.authenticate(null, unauthorized(request("expired")))
            }
            releaseRefresh.countDown()

            assertEquals("Bearer access-2", first.get()!!.header("Authorization"))
            assertEquals("Bearer access-2", second.get()!!.header("Authorization"))
            assertEquals(1, refreshCalls.get())
        } finally {
            executor.shutdownNow()
        }
    }

    @Test
    fun `refresh rejection clears the session and does not retry`() {
        val tokens = mockk<TokenManager>()
        val api = mockk<AuthApiService>()
        every { tokens.getAccessToken() } returns "expired"
        every { tokens.getRefreshToken() } returns "refresh-1"
        every { tokens.getCollegeId() } returns "college-1"
        every { tokens.clearTokens() } just runs
        coEvery { api.refresh(any()) } throws retrofit2.HttpException(
            retrofit2.Response.error<LoginResponseDto>(
                401,
                okhttp3.ResponseBody.create(null, "")
            )
        )

        val result = AuthAuthenticator(tokens, api)

        assertNull(result.authenticate(null, unauthorized(request("expired"))))
        verify(exactly = 1) { tokens.clearTokens() }
    }

    @Test
    fun `otp verification rejection does not trigger refresh or clear the session`() {
        val tokens = mockk<TokenManager>()
        val api = mockk<AuthApiService>()
        val otpRequest = Request.Builder()
            .url("https://example.test/api/v1/auth/otp/verify")
            .build()

        val result = AuthAuthenticator(tokens, api)
            .authenticate(null, unauthorized(otpRequest))

        assertNull(result)
        coVerify(exactly = 0) { api.refresh(any()) }
        verify(exactly = 0) { tokens.clearTokens() }
    }

    private fun stubTokens(
        tokens: TokenManager,
        access: AtomicReference<String>,
        refresh: AtomicReference<String>
    ) {
        every { tokens.getAccessToken() } answers { access.get() }
        every { tokens.getRefreshToken() } answers { refresh.get() }
        every { tokens.getCollegeId() } returns "college-1"
        every { tokens.saveTokens(any(), any()) } answers {
            access.set(firstArg())
            refresh.set(secondArg())
        }
    }

    private fun request(token: String): Request = Request.Builder()
        .url("https://example.test/api/v1/classes")
        .header("Authorization", "Bearer $token")
        .build()

    private fun unauthorized(request: Request): Response = Response.Builder()
        .request(request)
        .protocol(Protocol.HTTP_1_1)
        .code(401)
        .message("Unauthorized")
        .build()
}
