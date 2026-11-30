package com.campusone.app.feature.profile.data

import retrofit2.http.GET

interface ProfileApiService {

    @GET("api/v1/profile/me")
    suspend fun getProfile(): UserProfileResponseDto
}
