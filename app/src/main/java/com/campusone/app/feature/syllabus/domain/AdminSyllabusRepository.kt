package com.campusone.app.feature.syllabus.domain

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.data.AdminSyllabusSubjectDto
import com.campusone.app.feature.syllabus.data.AdminSyllabusVersionDetailDto
import com.campusone.app.feature.syllabus.data.AdminSyllabusVersionSummaryDto
import com.campusone.app.feature.syllabus.data.PageAdminSyllabusVersionSummaryDto

interface AdminSyllabusRepository {

    suspend fun listSubjects(): Resource<List<AdminSyllabusSubjectDto>>

    suspend fun uploadSyllabus(
        subjectId: String,
        fileBytes: ByteArray,
        fileName: String
    ): Resource<AdminSyllabusVersionSummaryDto>

    suspend fun listVersions(
        subjectId: String? = null,
        status: String? = null,
        page: Int = 0
    ): Resource<PageAdminSyllabusVersionSummaryDto>

    suspend fun getVersionDetails(versionId: String): Resource<AdminSyllabusVersionDetailDto>

    suspend fun publishVersion(versionId: String, reason: String? = null): Resource<Unit>

    suspend fun updateUnit(unitId: String, title: String): Resource<Unit>

    suspend fun updateTopic(topicId: String, title: String, description: String? = null): Resource<Unit>
}
