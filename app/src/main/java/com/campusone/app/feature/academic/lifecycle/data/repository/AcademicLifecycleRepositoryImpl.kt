package com.campusone.app.feature.academic.lifecycle.data.repository

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.academic.lifecycle.data.api.AcademicLifecycleApiService
import com.campusone.app.feature.academic.lifecycle.data.dto.*
import com.campusone.app.feature.academic.lifecycle.domain.repository.AcademicLifecycleRepository
import javax.inject.Inject

class AcademicLifecycleRepositoryImpl @Inject constructor(
    private val api: AcademicLifecycleApiService
) : AcademicLifecycleRepository {

    override suspend fun searchStudents(
        query: String?,
        sectionId: String?,
        semesterId: String?,
        programId: String?,
        page: Int
    ): Resource<PageAdminStudentSummary> {
        return try {
            val response = api.searchStudents(query, sectionId, semesterId, programId, page)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to search students")
        }
    }

    override suspend fun getStudentState(studentId: String): Resource<AcademicStateResponse> {
        return try {
            val response = api.getStudentState(studentId)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load academic state")
        }
    }

    override suspend fun getStudentHistory(studentId: String): Resource<List<AcademicHistoryResponse>> {
        return try {
            val response = api.getStudentHistory(studentId)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load academic history")
        }
    }

    override suspend fun promote(studentId: String, request: PromotionRequest): Resource<PromotionOperationResponse> {
        return try {
            val response = api.promote(studentId, request)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Promotion failed")
        }
    }

    override suspend fun bulkPromote(request: BulkPromotionRequest): Resource<PromotionOperationResponse> {
        return try {
            val response = api.bulkPromote(request)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Bulk promotion failed")
        }
    }

    override suspend fun getOperation(operationId: String): Resource<PromotionOperationResponse> {
        return try {
            val response = api.getOperation(operationId)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load operation status")
        }
    }

    override suspend fun correction(studentId: String, request: CorrectionRequest): Resource<PromotionOperationResponse> {
        return try {
            val response = api.correction(studentId, request)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Correction failed")
        }
    }

    override suspend fun sectionChange(studentId: String, request: SectionChangeRequest): Resource<PromotionOperationResponse> {
        return try {
            val response = api.sectionChange(studentId, request)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Section change failed")
        }
    }
}
