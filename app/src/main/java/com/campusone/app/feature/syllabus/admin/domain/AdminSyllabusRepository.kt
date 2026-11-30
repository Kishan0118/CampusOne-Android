package com.campusone.app.feature.syllabus.admin.domain

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.admin.data.AdminSyllabusVersionDetailDto
import com.campusone.app.feature.syllabus.admin.data.PageAdminSyllabusVersionSummary

interface AdminSyllabusRepository {
    suspend fun listVersions(
        subjectId: String? = null,
        status: String? = null,
        page: Int = 0
    ): Resource<PageAdminSyllabusVersionSummary>

    suspend fun getVersionDetails(versionId: String): Resource<AdminSyllabusVersionDetailDto>

    suspend fun publishVersion(versionId: String, reason: String? = null): Resource<Unit>

    suspend fun updateUnit(unitId: String, title: String): Resource<Unit>

    suspend fun updateTopic(
        topicId: String,
        title: String,
        description: String? = null
    ): Resource<Unit>
}
