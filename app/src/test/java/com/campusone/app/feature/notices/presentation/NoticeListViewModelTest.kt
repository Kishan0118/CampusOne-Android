package com.campusone.app.feature.notices.presentation

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.notices.data.PageNoticeDto
import com.campusone.app.feature.notices.domain.NoticeRepository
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
class NoticeListViewModelTest {

    private val repository = mockk<NoticeRepository>()
    private lateinit var viewModel: NoticeListViewModel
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
    fun `loadNotices success updates state`() = runTest {
        val page = PageNoticeDto(content = emptyList(), totalElements = 0, totalPages = 0, size = 20, number = 0)
        coEvery { repository.getMyNotices(any(), any(), any(), any()) } returns Resource.Success(page)

        viewModel = NoticeListViewModel(repository)

        assertTrue(viewModel.state.value is Resource.Success)
        assertEquals(page, (viewModel.state.value as Resource.Success).data)
    }

    @Test
    fun `loadNotices failure updates state`() = runTest {
        coEvery { repository.getMyNotices(any(), any(), any(), any()) } returns Resource.Error("Error")

        viewModel = NoticeListViewModel(repository)

        assertTrue(viewModel.state.value is Resource.Error)
    }
}
