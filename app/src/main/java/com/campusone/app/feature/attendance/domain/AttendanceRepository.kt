package com.campusone.app.feature.attendance.domain

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.attendance.data.AttendanceRecordDto
import com.campusone.app.feature.attendance.data.AttendanceRosterDto
import com.campusone.app.feature.attendance.data.AttendanceSummaryDto
import com.campusone.app.feature.attendance.data.MarkAttendanceRequestDto

interface AttendanceRepository {
    suspend fun getRoster(sessionId: String): Resource<AttendanceRosterDto>
    suspend fun markAttendanceList(sessionId: String, requests: List<MarkAttendanceRequestDto>): Resource<Unit>
    suspend fun bulkMarkPresent(sessionId: String): Resource<Unit>
    suspend fun getMySummary(): Resource<AttendanceSummaryDto>
    suspend fun getMyDetails(): Resource<List<AttendanceRecordDto>>
}
