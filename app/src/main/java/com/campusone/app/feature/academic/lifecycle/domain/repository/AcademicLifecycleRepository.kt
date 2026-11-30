package com.campusone.app.feature.academic.lifecycle.domain.repository

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.academic.lifecycle.data.dto.*

interface AcademicLifecycleRepository {
    suspend fun searchStudents(
        query: String? = null,
        sectionId: String? = null,
        semesterId: String? = null,
        programId: String? = null,
        page: Int = 0
    ): Resource<PageAdminStudentSummary>

    suspend fun getStudentState(studentId: String): Resource<AcademicStateResponse>
    suspend fun getStudentHistory(studentId: String): Resource<List<AcademicHistoryResponse>>
    suspend fun promote(studentId: String, request: PromotionRequest): Resource<PromotionOperationResponse>
    suspend fun bulkPromote(request: BulkPromotionRequest): Resource<PromotionOperationResponse>
    suspend fun getOperation(operationId: String): Resource<PromotionOperationResponse>
    suspend fun correction(studentId: String, request: CorrectionRequest): Resource<PromotionOperationResponse>
    suspend fun sectionChange(studentId: String, request: SectionChangeRequest): Resource<PromotionOperationResponse>
}
