package com.campusone.app.feature.notices.data

import kotlinx.serialization.Serializable

@Serializable
data class NoticeDto(
    val id: String,
    val title: String,
    val content: String,
    val category: String,
    val isImportant: Boolean,
    val status: String,
    val publisherName: String,
    val publishedAt: String? = null,
    val createdAt: String,
    val attachments: List<AttachmentDto> = emptyList()
)

@Serializable
data class AttachmentDto(
    val id: String,
    val fileName: String,
    val storageKey: String,
    val contentType: String,
    val fileSize: Long
)

@Serializable
data class PageNoticeDto(
    val content: List<NoticeDto>,
    val totalElements: Long,
    val totalPages: Int,
    val size: Int,
    val number: Int
)

@Serializable
data class NoticeCreateRequestDto(
    val title: String,
    val content: String,
    val category: String,
    val isImportant: Boolean,
    val target: TargetRequestDto
)

@Serializable
data class TargetRequestDto(
    val deptId: String? = null,
    val programId: String? = null,
    val semesterNumber: Int? = null,
    val sectionId: String? = null,
    val isGlobalCollege: Boolean = false
)
