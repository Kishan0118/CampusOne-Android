package com.campusone.app.feature.dashboard.data

import retrofit2.http.GET

interface DashboardApiService {

    @GET("api/v1/dashboard")
    suspend fun getDashboard(): DashboardResponseDto
}
