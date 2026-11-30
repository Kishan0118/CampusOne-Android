package com.campusone.app.feature.admin.users.presentation

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.users.data.AdminUserProvisioningOptionsDto
import com.campusone.app.feature.admin.users.data.CreateStudentRequestDto
import com.campusone.app.feature.admin.users.data.CreateTeacherRequestDto
import com.campusone.app.feature.admin.users.data.DepartmentOptionDto
import com.campusone.app.feature.admin.users.data.ProvisionedUserResponseDto
import com.campusone.app.feature.admin.users.data.SectionOptionDto
import com.campusone.app.feature.admin.users.domain.AdminUserProvisioningRepository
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class AdminUserProvisioningViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `loads tenant catalogs and provisions teacher with selected department`() = runTest {
        val department = DepartmentOptionDto("department-id", "Computer Science")
        val options = AdminUserProvisioningOptionsDto(listOf(department), emptyList())
        val created = ProvisionedUserResponseDto("user-id", "profile-id", "Teacher One", "teacher@example.test", "TEACHER")
        val repository = mockk<AdminUserProvisioningRepository>()
        coEvery { repository.getOptions() } returns Resource.Success(options)
        coEvery { repository.createTeacher(any()) } returns Resource.Success(created)

        val viewModel = AdminUserProvisioningViewModel(repository)
        advanceUntilIdle()

        assertEquals(listOf(department), viewModel.state.value.departments)
        viewModel.updateFullName("Teacher One")
        viewModel.updateEmail("teacher@example.test")
        viewModel.updateEmployeeId("EMP-1")
        viewModel.selectDepartment(department)
        viewModel.submit()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.createTeacher(CreateTeacherRequestDto(
                "Teacher One",
                "teacher@example.test",
                "EMP-1",
                "department-id"
            ))
        }
        assertEquals(created, viewModel.state.value.createdUser)
        assertEquals("", viewModel.state.value.fullName)
    }

    @Test
    fun `requires enrollment number and section before creating student`() = runTest {
        val section = SectionOptionDto("section-id", "A", "Computer Science", 2026, 1)
        val repository = mockk<AdminUserProvisioningRepository>()
        coEvery { repository.getOptions() } returns Resource.Success(
            AdminUserProvisioningOptionsDto(emptyList(), listOf(section))
        )
        coEvery { repository.createStudent(any()) } returns Resource.Success(
            ProvisionedUserResponseDto("user-id", "profile-id", "Student One", "student@example.test", "STUDENT")
        )

        val viewModel = AdminUserProvisioningViewModel(repository)
        advanceUntilIdle()
        viewModel.selectRole(ProvisioningRole.STUDENT)
        viewModel.updateFullName("Student One")
        viewModel.updateEmail("student@example.test")
        viewModel.updateEnrollmentNumber("ENR-1")
        viewModel.selectSection(section)
        viewModel.submit()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.createStudent(CreateStudentRequestDto(
                "Student One",
                "student@example.test",
                "ENR-1",
                "section-id"
            ))
        }
        assertNotNull(viewModel.state.value.createdUser)
    }

    @Test
    fun `invalid email is rejected locally`() = runTest {
        val repository = mockk<AdminUserProvisioningRepository>()
        coEvery { repository.getOptions() } returns Resource.Success(
            AdminUserProvisioningOptionsDto(listOf(DepartmentOptionDto("department-id", "CS")), emptyList())
        )
        val viewModel = AdminUserProvisioningViewModel(repository)
        advanceUntilIdle()

        viewModel.updateFullName("Teacher One")
        viewModel.updateEmail("invalid-email")
        viewModel.updateEmployeeId("EMP-1")
        viewModel.selectDepartment(DepartmentOptionDto("department-id", "CS"))
        viewModel.submit()
        advanceUntilIdle()

        assertEquals("Enter a valid email", viewModel.state.value.error)
        assertNull(viewModel.state.value.createdUser)
        coVerify(exactly = 0) { repository.createTeacher(any()) }
    }

    class MainDispatcherRule : TestWatcher() {
        override fun starting(description: Description) {
            Dispatchers.setMain(StandardTestDispatcher())
        }

        override fun finished(description: Description) {
            Dispatchers.resetMain()
        }
    }
}
