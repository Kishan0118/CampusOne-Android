package com.campusone.app.feature.dashboard.data

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.dashboard.domain.DashboardRepository
import javax.inject.Inject

class DashboardRepositoryImpl @Inject constructor(
    private val api: DashboardApiService
) : DashboardRepository {

    override suspend fun getDashboard(): Resource<DashboardResponseDto> {
        return try {
            val response = api.getDashboard()
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load dashboard")
        }
    }
}
