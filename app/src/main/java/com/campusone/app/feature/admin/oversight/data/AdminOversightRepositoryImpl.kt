package com.campusone.app.feature.admin.oversight.data

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.oversight.domain.AdminOversightRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class AdminOversightRepositoryImpl @Inject constructor(
    private val api: AdminOversightApiService
) : AdminOversightRepository {

    override suspend fun getClasses(
        fromDate: String,
        toDate: String,
        status: String?,
        page: Int
    ): Resource<AdminClassSessionPageDto> = try {
        Resource.Success(api.getClasses(fromDate, toDate, status, page))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to load class sessions")
    }

    override suspend fun getAttendance(
        sessionId: String
    ): Resource<AdminAttendanceSessionDetailsDto> = try {
        Resource.Success(api.getAttendance(sessionId))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to load attendance details")
    }
}
