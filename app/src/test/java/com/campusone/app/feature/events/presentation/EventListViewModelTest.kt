package com.campusone.app.feature.events.presentation

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.events.data.PageEventDto
import com.campusone.app.feature.events.domain.EventRepository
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
class EventListViewModelTest {

    private val repository = mockk<EventRepository>()
    private lateinit var viewModel: EventListViewModel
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
    fun `loadEvents success updates state`() = runTest {
        val page = PageEventDto(content = emptyList(), totalElements = 0, totalPages = 0, size = 20, number = 0)
        coEvery { repository.getMyEvents(any(), any()) } returns Resource.Success(page)

        viewModel = EventListViewModel(repository)

        assertTrue(viewModel.state.value is Resource.Success)
        assertEquals(page, (viewModel.state.value as Resource.Success).data)
    }

    @Test
    fun `loadEvents failure updates state`() = runTest {
        coEvery { repository.getMyEvents(any(), any()) } returns Resource.Error("Error")

        viewModel = EventListViewModel(repository)

        assertTrue(viewModel.state.value is Resource.Error)
    }
}
