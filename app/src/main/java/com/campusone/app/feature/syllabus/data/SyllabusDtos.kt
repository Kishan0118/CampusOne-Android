package com.campusone.app.feature.syllabus.data

import kotlinx.serialization.Serializable

@Serializable
data class SyllabusResponseDto(
    val totalTopics: Long,
    val completedTopics: Long,
    val percentage: Double,
    val subjects: List<SubjectSummaryDto>
)

@Serializable
data class SubjectSummaryDto(
    val id: String,
    val code: String,
    val name: String,
    val percentage: Double
)

@Serializable
data class SubjectDetailDto(
    val id: String,
    val code: String,
    val name: String,
    val percentage: Double,
    val units: List<UnitDetailDto>
)

@Serializable
data class UnitDetailDto(
    val id: String,
    val title: String,
    val orderIndex: Int,
    val percentage: Double,
    val topics: List<TopicProgressDto>
)

@Serializable
data class TopicProgressDto(
    val id: String,
    val title: String,
    val isCompleted: Boolean,
    val orderIndex: Int
)
