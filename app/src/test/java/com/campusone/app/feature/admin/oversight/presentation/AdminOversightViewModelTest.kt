package com.campusone.app.feature.admin.oversight.presentation

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.oversight.data.AdminAttendanceSessionDetailsDto
import com.campusone.app.feature.admin.oversight.data.AdminClassSessionPageDto
import com.campusone.app.feature.admin.oversight.data.AdminClassSessionSummaryDto
import com.campusone.app.feature.admin.oversight.domain.AdminOversightRepository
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
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class AdminOversightViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `loads a seven day class range and filters status`() = runTest {
        val session = classSession()
        val repository = mockk<AdminOversightRepository>()
        coEvery { repository.getClasses(any(), any(), any(), any()) } returns Resource.Success(
            AdminClassSessionPageDto(listOf(session), 0, 20, 1, 1)
        )

        val viewModel = AdminOversightViewModel(repository)
        advanceUntilIdle()
        viewModel.selectStatus("COMPLETED")
        advanceUntilIdle()

        assertEquals(listOf(session), viewModel.state.value.sessions)
        coVerify(exactly = 1) {
            repository.getClasses(any(), any(), "COMPLETED", 0)
        }
    }

    @Test
    fun `loads session attendance details`() = runTest {
        val session = classSession()
        val details = AdminAttendanceSessionDetailsDto(session, 1, 0, emptyList())
        val repository = mockk<AdminOversightRepository>()
        coEvery { repository.getClasses(any(), any(), any(), any()) } returns Resource.Success(
            AdminClassSessionPageDto(emptyList(), 0, 20, 0, 0)
        )
        coEvery { repository.getAttendance(session.id) } returns Resource.Success(details)

        val viewModel = AdminOversightViewModel(repository)
        advanceUntilIdle()
        viewModel.loadAttendance(session.id)
        advanceUntilIdle()

        assertEquals(details, viewModel.state.value.attendanceDetails)
        viewModel.clearAttendance()
        assertNull(viewModel.state.value.attendanceDetails)
    }

    private fun classSession() = AdminClassSessionSummaryDto(
        id = "session-id",
        sessionDate = "2026-04-10",
        startTime = "09:00:00",
        endTime = "10:00:00",
        subjectName = "Mathematics",
        sectionName = "A",
        programName = "Computer Science",
        cohortStartYear = 2026,
        teacherName = "Teacher One",
        roomName = "Room 101",
        status = "COMPLETED"
    )

    class MainDispatcherRule : TestWatcher() {
        override fun starting(description: Description) {
            Dispatchers.setMain(StandardTestDispatcher())
        }

        override fun finished(description: Description) {
            Dispatchers.resetMain()
        }
    }
}
