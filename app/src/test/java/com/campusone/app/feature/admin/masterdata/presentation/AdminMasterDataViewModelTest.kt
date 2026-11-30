package com.campusone.app.feature.admin.masterdata.presentation

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.masterdata.data.*
import com.campusone.app.feature.admin.masterdata.domain.*
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class AdminMasterDataViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `loads all tenant master data and creates a program with selected department`() = runTest {
        val department = DepartmentDto("dep-1", "Engineering", "ENG", true)
        val snapshot = snapshot(departments = listOf(department))
        val repository = repositoryWithLoad(snapshot)
        coEvery { repository.createProgram(any()) } returns Resource.Success(
            ProgramDto("program-1", "BTech", "BT", "dep-1", "Engineering", 8, true)
        )

        val viewModel = AdminMasterDataViewModel(repository)
        advanceUntilIdle()
        assertEquals(listOf(department), viewModel.state.value.data.departments)

        viewModel.createProgram("BTech", "BT", "dep-1", "8")
        advanceUntilIdle()

        coVerify { repository.createProgram(ProgramRequest("BTech", "BT", "dep-1", 8)) }
        assertEquals("Program created", viewModel.state.value.success)
        assertEquals(snapshot, viewModel.state.value.data)
    }

    @Test
    fun `reports empty successful lists without inventing records`() = runTest {
        val repository = repositoryWithLoad(snapshot())
        val viewModel = AdminMasterDataViewModel(repository)
        assertTrue(viewModel.state.value.loading)
        advanceUntilIdle()

        assertTrue(viewModel.state.value.data.departments.isEmpty())
        assertTrue(viewModel.state.value.data.sections.isEmpty())
        assertEquals(null, viewModel.state.value.error)
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun `surfaces load errors and leaves retry available`() = runTest {
        val repository = mockk<AdminMasterDataRepository>()
        coEvery { repository.load() } returns Resource.Error("Unable to reach master data service")

        val viewModel = AdminMasterDataViewModel(repository)
        advanceUntilIdle()

        assertEquals("Unable to reach master data service", viewModel.state.value.error)
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun `rejects missing required fields and selections for every master data form`() = runTest {
        val repository = repositoryWithLoad(snapshot())
        val viewModel = AdminMasterDataViewModel(repository)
        advanceUntilIdle()

        viewModel.createDepartment("  ", null)
        assertEquals("Department name is required", viewModel.state.value.error)
        viewModel.createProgram(" ", null, "department-1", "8")
        assertEquals("Program name is required", viewModel.state.value.error)
        viewModel.createProgram("Program", null, null, "8")
        assertEquals("Department is required", viewModel.state.value.error)
        viewModel.createAcademicYear("", "2026-01-01", "2026-06-30")
        assertEquals("Academic year name is required", viewModel.state.value.error)
        viewModel.createAcademicYear("2026-27", "", "2027-06-30")
        assertEquals("Start date is required", viewModel.state.value.error)
        viewModel.createSemester(null, "1", "Autumn", "2026-01-01", "2026-06-30")
        assertEquals("Academic year is required", viewModel.state.value.error)
        viewModel.createSemester("year-1", "1", " ", "2026-01-01", "2026-06-30")
        assertEquals("Term name is required", viewModel.state.value.error)
        viewModel.createCohort(null, "2026", "2030")
        assertEquals("Program is required", viewModel.state.value.error)
        viewModel.createCohort("program-1", "", "2030")
        assertEquals("Start year is required", viewModel.state.value.error)
        viewModel.createSection(null, "semester-1", "A")
        assertEquals("Cohort is required", viewModel.state.value.error)
        viewModel.createSection("cohort-1", null, "A")
        assertEquals("Current semester is required", viewModel.state.value.error)
        viewModel.createSection("cohort-1", "semester-1", " ")
        assertEquals("Section name is required", viewModel.state.value.error)

        verifyNoCreation(repository)
        assertFalse(viewModel.state.value.createSucceeded)
    }

    @Test
    fun `rejects invalid numbers and date ranges before making requests`() = runTest {
        val repository = repositoryWithLoad(snapshot())
        val viewModel = AdminMasterDataViewModel(repository)
        advanceUntilIdle()

        viewModel.createProgram("Program", null, "department-1", "not a number")
        assertEquals("Duration in semesters must be a positive whole number", viewModel.state.value.error)
        viewModel.createSemester("year-1", "0", "Autumn", "2026-01-01", "2026-06-30")
        assertEquals("Semester number must be a positive whole number", viewModel.state.value.error)
        viewModel.createAcademicYear("2026-27", "not-a-date", "2027-06-30")
        assertEquals("Enter the start date in YYYY-MM-DD format", viewModel.state.value.error)
        viewModel.createAcademicYear("2026-27", "2027-01-01", "2026-12-31")
        assertEquals("End date must be on or after the start date", viewModel.state.value.error)
        viewModel.createCohort("program-1", "2030", "2029")
        assertEquals("Expected end year must be the same as or later than the start year", viewModel.state.value.error)

        verifyNoCreation(repository)
    }

    @Test
    fun `creation failure preserves the form submission state and exposes the API error`() = runTest {
        val repository = repositoryWithLoad(snapshot())
        coEvery { repository.createDepartment(any()) } returns Resource.Error("Department name already exists in this college")
        val viewModel = AdminMasterDataViewModel(repository)
        advanceUntilIdle()

        viewModel.prepareCreate()
        viewModel.createDepartment("Engineering", "ENG")
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.createDepartment(DepartmentRequest("Engineering", "ENG")) }
        coVerify(exactly = 1) { repository.load() }
        assertEquals("Department name already exists in this college", viewModel.state.value.error)
        assertNull(viewModel.state.value.success)
        assertFalse(viewModel.state.value.createSucceeded)
    }

    @Test
    fun `successful creation signals dialog completion and reloads the list`() = runTest {
        val department = DepartmentDto("dep-1", "Engineering", "ENG", true)
        val repository = repositoryWithLoad(snapshot(departments = listOf(department)))
        coEvery { repository.createDepartment(any()) } returns Resource.Success(department)
        val viewModel = AdminMasterDataViewModel(repository)
        advanceUntilIdle()

        viewModel.prepareCreate()
        viewModel.createDepartment("Engineering", "ENG")
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.createDepartment(DepartmentRequest("Engineering", "ENG")) }
        coVerify(exactly = 2) { repository.load() }
        assertTrue(viewModel.state.value.createSucceeded)
        assertEquals("Department created", viewModel.state.value.success)
        assertEquals(listOf(department), viewModel.state.value.data.departments)
    }

    private fun repositoryWithLoad(data: MasterDataSnapshot): AdminMasterDataRepository {
        val repository = mockk<AdminMasterDataRepository>()
        coEvery { repository.load() } returns Resource.Success(data)
        return repository
    }

    private fun snapshot(
        departments: List<DepartmentDto> = emptyList()
    ) = MasterDataSnapshot(departments, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())

    private fun verifyNoCreation(repository: AdminMasterDataRepository) {
        coVerify(exactly = 0) { repository.createDepartment(any()) }
        coVerify(exactly = 0) { repository.createProgram(any()) }
        coVerify(exactly = 0) { repository.createAcademicYear(any()) }
        coVerify(exactly = 0) { repository.createSemester(any()) }
        coVerify(exactly = 0) { repository.createCohort(any()) }
        coVerify(exactly = 0) { repository.createSection(any()) }
    }

    class MainDispatcherRule : TestWatcher() {
        override fun starting(description: Description) = Dispatchers.setMain(StandardTestDispatcher())
        override fun finished(description: Description) = Dispatchers.resetMain()
    }
}
