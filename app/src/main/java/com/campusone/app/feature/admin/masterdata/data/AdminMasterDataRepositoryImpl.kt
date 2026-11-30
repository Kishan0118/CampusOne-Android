package com.campusone.app.feature.admin.masterdata.data

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.masterdata.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

class AdminMasterDataRepositoryImpl @Inject constructor(
    private val api: AdminMasterDataApiService
) : AdminMasterDataRepository {
    override suspend fun load(): Resource<MasterDataSnapshot> = attempt("Failed to load master data") {
        coroutineScope {
            val departments = async { api.departments() }
            val programs = async { api.programs() }
            val years = async { api.academicYears() }
            val semesters = async { api.semesters() }
            val cohorts = async { api.cohorts() }
            val sections = async { api.sections() }
            MasterDataSnapshot(departments.await(), programs.await(), years.await(), semesters.await(), cohorts.await(), sections.await())
        }
    }
    override suspend fun createDepartment(request: DepartmentRequest) = attempt("Failed to create department") { api.createDepartment(request) }
    override suspend fun createProgram(request: ProgramRequest) = attempt("Failed to create program") { api.createProgram(request) }
    override suspend fun createAcademicYear(request: AcademicYearRequest) = attempt("Failed to create academic year") { api.createAcademicYear(request) }
    override suspend fun createSemester(request: SemesterRequest) = attempt("Failed to create semester") { api.createSemester(request) }
    override suspend fun createCohort(request: CohortRequest) = attempt("Failed to create cohort") { api.createCohort(request) }
    override suspend fun createSection(request: SectionRequest) = attempt("Failed to create section") { api.createSection(request) }

    override suspend fun setActive(type: MasterDataType, id: String, active: Boolean): Resource<Any> = attempt("Failed to update status") {
        val request = ActiveStatusRequest(active)
        when (type) {
            MasterDataType.DEPARTMENT -> api.setDepartmentActive(id, request)
            MasterDataType.PROGRAM -> api.setProgramActive(id, request)
            MasterDataType.SEMESTER -> api.setSemesterActive(id, request)
            MasterDataType.SECTION -> api.setSectionActive(id, request)
            else -> Unit
        }
    }

    private suspend fun <T> attempt(message: String, block: suspend () -> T): Resource<T> = try {
        Resource.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Error(e.message ?: message)
    }
}
