package com.campusone.app.feature.syllabus.domain

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.data.SubjectDetailDto
import com.campusone.app.feature.syllabus.data.SyllabusResponseDto

interface SyllabusRepository {
    suspend fun getMySyllabus(): Resource<SyllabusResponseDto>
    suspend fun getSubjectDetails(subjectId: String): Resource<SubjectDetailDto>
    suspend fun markTopicComplete(topicId: String): Resource<Unit>
    suspend fun markTopicIncomplete(topicId: String): Resource<Unit>
}
