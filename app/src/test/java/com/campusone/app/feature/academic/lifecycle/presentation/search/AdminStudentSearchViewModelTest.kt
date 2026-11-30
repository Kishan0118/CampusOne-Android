package com.campusone.app.feature.academic.lifecycle.presentation.search

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.academic.lifecycle.data.dto.PageAdminStudentSummary
import com.campusone.app.feature.academic.lifecycle.domain.repository.AcademicLifecycleRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminStudentSearchViewModelTest {

    private val repository = mockk<AcademicLifecycleRepository>()
    private lateinit var viewModel: AdminStudentSearchViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `search success updates state`() = runTest {
        val page = PageAdminStudentSummary(content = emptyList(), totalElements = 0, totalPages = 0, size = 20, number = 0)
        coEvery { repository.searchStudents(any(), any(), any(), any(), any()) } returns Resource.Success(page)

        viewModel = AdminStudentSearchViewModel(repository)

        assertTrue(viewModel.state.value is Resource.Success)
        assertEquals(page, (viewModel.state.value as Resource.Success).data)
    }

    @Test
    fun `search failure updates state`() = runTest {
        coEvery { repository.searchStudents(any(), any(), any(), any(), any()) } returns Resource.Error("Error")

        viewModel = AdminStudentSearchViewModel(repository)

        assertTrue(viewModel.state.value is Resource.Error)
    }
}
