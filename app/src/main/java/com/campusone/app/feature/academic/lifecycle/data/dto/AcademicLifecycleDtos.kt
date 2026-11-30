package com.campusone.app.feature.academic.lifecycle.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class AdminStudentSummaryResponse(
    val studentId: String,
    val fullName: String,
    val enrollmentNumber: String,
    val sectionId: String,
    val sectionName: String,
    val programId: String,
    val programName: String,
    val semesterId: String,
    val semesterNumber: Int
)

@Serializable
data class AcademicStateResponse(
    val id: String,
    val studentId: String,
    val collegeId: String,
    val academicYearId: String,
    val semesterId: String,
    val semesterNumber: Int,
    val programId: String,
    val departmentId: String,
    val cohortId: String,
    val sectionId: String,
    val enrollmentStatus: String,
    val effectiveFrom: String,
    val updatedAt: String,
    val version: Long
)

@Serializable
data class AcademicHistoryResponse(
    val id: String,
    val studentId: String,
    val semesterId: String,
    val semesterNumber: Int,
    val programId: String,
    val departmentId: String,
    val cohortId: String,
    val sectionId: String,
    val enrollmentStatus: String,
    val effectiveFrom: String,
    val effectiveTo: String? = null,
    val operationId: String? = null,
    val correctionOfHistoryId: String? = null
)

@Serializable
data class PromotionRequest(
    val idempotencyKey: String,
    val expectedSourceStateId: String,
    val expectedSourceVersion: Long?,
    val targetSemesterId: String? = null,
    val targetSectionId: String? = null,
    val reason: String? = null
)

@Serializable
data class BulkPromotionRequest(
    val idempotencyKey: String,
    val students: List<PromotionStudentRequest>,
    val reason: String? = null
)

@Serializable
data class PromotionStudentRequest(
    val studentId: String,
    val expectedSourceStateId: String,
    val expectedSourceVersion: Long?,
    val targetSemesterId: String? = null,
    val targetSectionId: String? = null
)

@Serializable
data class CorrectionRequest(
    val idempotencyKey: String,
    val historyId: String,
    val expectedSourceStateId: String,
    val expectedSourceVersion: Long?,
    val reason: String? = null
)

@Serializable
data class SectionChangeRequest(
    val idempotencyKey: String,
    val expectedSourceStateId: String,
    val expectedSourceVersion: Long?,
    val targetSectionId: String,
    val reason: String? = null
)

@Serializable
data class PromotionOperationResponse(
    val operationId: String,
    val operationType: String,
    val status: String,
    val idempotencyKey: String,
    val requestedAt: String,
    val completedAt: String? = null,
    val items: List<PromotionOperationItemResponse>
)

@Serializable
data class PromotionOperationItemResponse(
    val itemId: String,
    val studentId: String,
    val status: String,
    val errorCode: String? = null,
    val errorMessage: String? = null,
    val historyId: String? = null
)

@Serializable
data class PageAdminStudentSummary(
    val content: List<AdminStudentSummaryResponse>,
    val totalElements: Long,
    val totalPages: Int,
    val size: Int,
    val number: Int
)
