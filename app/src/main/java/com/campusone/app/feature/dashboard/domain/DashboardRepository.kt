package com.campusone.app.feature.dashboard.domain

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.dashboard.data.DashboardResponseDto

interface DashboardRepository {
    suspend fun getDashboard(): Resource<DashboardResponseDto>
}
