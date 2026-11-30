package com.campusone.app.feature.syllabus.data

import kotlinx.serialization.Serializable

@Serializable
data class AdminSyllabusSubjectDto(
    val subjectId: String,
    val code: String,
    val name: String
)

@Serializable
data class AdminSyllabusVersionSummaryDto(
    val versionId: String,
    val subjectId: String,
    val subjectCode: String,
    val subjectName: String,
    val versionNumber: Int,
    val status: String,
    val createdAt: String,
    val createdBy: String? = null,
    val publishedAt: String? = null,
    val publishedBy: String? = null,
    val changeReason: String? = null
)

@Serializable
data class PageAdminSyllabusVersionSummaryDto(
    val content: List<AdminSyllabusVersionSummaryDto>,
    val totalElements: Long,
    val totalPages: Int,
    val size: Int,
    val number: Int
)

@Serializable
data class AdminSyllabusVersionDetailDto(
    val versionId: String,
    val subjectId: String,
    val subjectCode: String,
    val subjectName: String,
    val versionNumber: Int,
    val status: String,
    val createdAt: String,
    val createdBy: String? = null,
    val publishedAt: String? = null,
    val publishedBy: String? = null,
    val changeReason: String? = null,
    val sourceDocument: AdminSourceDocDto? = null,
    val units: List<AdminUnitDto>
)

@Serializable
data class AdminSourceDocDto(
    val id: String,
    val originalFilename: String,
    val uploadedAt: String
)

@Serializable
data class AdminUnitDto(
    val id: String,
    val title: String,
    val orderIndex: Int,
    val topics: List<AdminTopicDto>
)

@Serializable
data class AdminTopicDto(
    val id: String,
    val title: String,
    val description: String? = null,
    val orderIndex: Int,
    val isActive: Boolean
)
