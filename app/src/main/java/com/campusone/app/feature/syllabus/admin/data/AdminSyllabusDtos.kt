package com.campusone.app.feature.syllabus.admin.data

import kotlinx.serialization.Serializable

@Serializable
data class AdminSyllabusVersionSummaryDto(
    val versionId: String,
    val subjectId: String,
    val subjectCode: String,
    val subjectName: String,
    val versionNumber: Int,
    val status: String,
    val createdAt: String,
    val createdBy: String,
    val publishedAt: String? = null,
    val publishedBy: String? = null,
    val changeReason: String? = null
)

@Serializable
data class PageAdminSyllabusVersionSummary(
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
    val createdBy: String,
    val publishedAt: String? = null,
    val publishedBy: String? = null,
    val changeReason: String? = null,
    val sourceDocument: SourceDocDto? = null,
    val units: List<AdminUnitDto> = emptyList()
)

@Serializable
data class SourceDocDto(
    val id: String,
    val originalFilename: String,
    val uploadedAt: String
)

@Serializable
data class AdminUnitDto(
    val id: String,
    val title: String,
    val orderIndex: Int,
    val topics: List<AdminTopicDto> = emptyList()
)

@Serializable
data class AdminTopicDto(
    val id: String,
    val title: String,
    val description: String? = null,
    val orderIndex: Int,
    val isActive: Boolean
)
