package com.campusone.app.feature.auth.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {

    @GET("api/v1/auth/colleges")
    suspend fun getColleges(): List<CollegeOptionDto>

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequestDto): LoginResponseDto

    @POST("api/v1/auth/otp/request")
    suspend fun requestOtp(@Body request: OtpRequestDto): OtpResponseDto

    @POST("api/v1/auth/otp/verify")
    suspend fun verifyOtp(@Body request: OtpVerificationRequestDto): LoginResponseDto

    @POST("api/v1/auth/refresh")
    suspend fun refresh(@Body request: RefreshRequestDto): LoginResponseDto

    @POST("api/v1/auth/password-reset/request")
    suspend fun requestPasswordReset(@Body request: PasswordResetRequestDto): PasswordResetRequestResponseDto

    @POST("api/v1/auth/password-reset/verify")
    suspend fun verifyPasswordReset(@Body request: PasswordResetVerifyDto): PasswordResetVerifyResponseDto

    @POST("api/v1/auth/password-reset/complete")
    suspend fun completePasswordReset(@Body request: PasswordResetCompleteDto): PasswordResetRequestResponseDto
}
