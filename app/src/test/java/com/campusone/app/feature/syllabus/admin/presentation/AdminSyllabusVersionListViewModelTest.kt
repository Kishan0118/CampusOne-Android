package com.campusone.app.feature.syllabus.admin.presentation

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.data.PageAdminSyllabusVersionSummaryDto
import com.campusone.app.feature.syllabus.domain.AdminSyllabusRepository
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.coVerify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminSyllabusVersionListViewModelTest {

    private val repository = mockk<AdminSyllabusRepository>()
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
    fun `loadVersions success updates state`() = runTest {
        val page = PageAdminSyllabusVersionSummaryDto(emptyList(), 0, 0, 20, 0)
        coEvery { repository.listVersions(any(), any(), any()) } returns Resource.Success(page)

        val viewModel = AdminSyllabusVersionListViewModel(repository)

        assertTrue(viewModel.state.value is Resource.Success)
    }

    @Test
    fun `onStatusChange reloads versions`() = runTest {
        val page = PageAdminSyllabusVersionSummaryDto(emptyList(), 0, 0, 20, 0)
        coEvery { repository.listVersions(any(), any(), any()) } returns Resource.Success(page)
        val viewModel = AdminSyllabusVersionListViewModel(repository)
        
        viewModel.onStatusChange("PUBLISHED")
        
        coVerify { repository.listVersions(subjectId = null, status = "PUBLISHED", page = 0) }
    }

    @Test
    fun `nextPage reloads versions`() = runTest {
        val page = PageAdminSyllabusVersionSummaryDto(emptyList(), 10, 2, 5, 0)
        coEvery { repository.listVersions(any(), any(), 0) } returns Resource.Success(page)
        coEvery { repository.listVersions(any(), any(), 1) } returns Resource.Success(page.copy(number = 1))
        
        val viewModel = AdminSyllabusVersionListViewModel(repository)
        viewModel.nextPage()
        
        coVerify { repository.listVersions(subjectId = null, status = null, page = 1) }
    }
}
