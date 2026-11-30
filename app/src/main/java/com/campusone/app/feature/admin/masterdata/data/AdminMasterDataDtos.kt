package com.campusone.app.feature.admin.masterdata.data

import kotlinx.serialization.Serializable

@Serializable data class ActiveStatusRequest(val active: Boolean)
@Serializable data class DepartmentRequest(val name: String, val code: String? = null)
@Serializable data class DepartmentDto(val id: String, val name: String, val code: String? = null, val active: Boolean)
@Serializable data class ProgramRequest(val name: String, val code: String? = null, val departmentId: String, val durationSemesters: Int)
@Serializable data class ProgramDto(val id: String, val name: String, val code: String? = null, val departmentId: String, val departmentName: String, val durationSemesters: Int, val active: Boolean)
@Serializable data class AcademicYearRequest(val name: String, val startDate: String, val endDate: String)
@Serializable data class AcademicYearDto(val id: String, val name: String, val startDate: String, val endDate: String)
@Serializable data class SemesterRequest(val academicYearId: String, val semesterNumber: Int, val termName: String, val startDate: String, val endDate: String)
@Serializable data class SemesterDto(val id: String, val academicYearId: String, val academicYearName: String, val semesterNumber: Int, val termName: String, val startDate: String, val endDate: String, val active: Boolean)
@Serializable data class CohortRequest(val programId: String, val startYear: Int, val expectedEndYear: Int)
@Serializable data class CohortDto(val id: String, val programId: String, val programName: String, val startYear: Int, val expectedEndYear: Int)
@Serializable data class SectionRequest(val cohortId: String, val currentSemesterId: String, val name: String)
@Serializable data class SectionDto(val id: String, val cohortId: String, val programId: String, val cohortStartYear: Int, val currentSemesterId: String, val semesterNumber: Int, val name: String, val active: Boolean)
