package com.campusone.app.feature.admin.masterdata.domain

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.masterdata.data.*

interface AdminMasterDataRepository {
    suspend fun load(): Resource<MasterDataSnapshot>
    suspend fun createDepartment(request: DepartmentRequest): Resource<DepartmentDto>
    suspend fun createProgram(request: ProgramRequest): Resource<ProgramDto>
    suspend fun createAcademicYear(request: AcademicYearRequest): Resource<AcademicYearDto>
    suspend fun createSemester(request: SemesterRequest): Resource<SemesterDto>
    suspend fun createCohort(request: CohortRequest): Resource<CohortDto>
    suspend fun createSection(request: SectionRequest): Resource<SectionDto>
    suspend fun setActive(type: MasterDataType, id: String, active: Boolean): Resource<Any>
}

data class MasterDataSnapshot(
    val departments: List<DepartmentDto>,
    val programs: List<ProgramDto>,
    val academicYears: List<AcademicYearDto>,
    val semesters: List<SemesterDto>,
    val cohorts: List<CohortDto>,
    val sections: List<SectionDto>
)

enum class MasterDataType { DEPARTMENT, PROGRAM, ACADEMIC_YEAR, SEMESTER, COHORT, SECTION }
