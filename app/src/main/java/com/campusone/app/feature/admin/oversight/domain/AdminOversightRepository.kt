package com.campusone.app.feature.admin.oversight.domain

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.oversight.data.AdminAttendanceSessionDetailsDto
import com.campusone.app.feature.admin.oversight.data.AdminClassSessionPageDto

interface AdminOversightRepository {
    suspend fun getClasses(
        fromDate: String,
        toDate: String,
        status: String?,
        page: Int
    ): Resource<AdminClassSessionPageDto>

    suspend fun getAttendance(sessionId: String): Resource<AdminAttendanceSessionDetailsDto>
}
