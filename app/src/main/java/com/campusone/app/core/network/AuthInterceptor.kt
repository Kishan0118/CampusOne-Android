package com.campusone.app.core.network

import com.campusone.app.core.security.TokenManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath
        val isPublicAuthEndpoint = path.endsWith("/api/v1/auth/login") ||
            path.endsWith("/api/v1/auth/refresh") ||
            path.endsWith("/api/v1/auth/otp/request") ||
            path.endsWith("/api/v1/auth/otp/verify")
        if (isPublicAuthEndpoint) {
            return chain.proceed(originalRequest)
        }

        val token = tokenManager.getAccessToken()
        return if (token == null) {
            chain.proceed(originalRequest)
        } else {
            chain.proceed(
                originalRequest.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            )
        }
    }
}
