package com.campusone.app.feature.attendance.data

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.attendance.domain.AttendanceRepository
import javax.inject.Inject

class AttendanceRepositoryImpl @Inject constructor(
    private val api: AttendanceApiService
) : AttendanceRepository {

    override suspend fun getRoster(sessionId: String): Resource<AttendanceRosterDto> {
        return try {
            val response = api.getRoster(sessionId)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load roster")
        }
    }

    override suspend fun markAttendanceList(sessionId: String, requests: List<MarkAttendanceRequestDto>): Resource<Unit> {
        return try {
            api.markAttendanceList(sessionId, requests)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to submit attendance")
        }
    }

    override suspend fun bulkMarkPresent(sessionId: String): Resource<Unit> {
        return try {
            api.bulkMarkPresent(sessionId)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to mark all present")
        }
    }

    override suspend fun getMySummary(): Resource<AttendanceSummaryDto> {
        return try {
            val response = api.getMySummary()
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load attendance summary")
        }
    }

    override suspend fun getMyDetails(): Resource<List<AttendanceRecordDto>> {
        return try {
            val response = api.getMyDetails()
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load attendance details")
        }
    }
}
