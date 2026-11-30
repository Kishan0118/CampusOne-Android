package com.campusone.app.feature.syllabus.presentation

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.data.SyllabusResponseDto
import com.campusone.app.feature.syllabus.domain.SyllabusRepository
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
class SyllabusOverviewViewModelTest {

    private val repository = mockk<SyllabusRepository>()
    private lateinit var viewModel: SyllabusOverviewViewModel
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
    fun `loadSyllabus success updates state to Success`() = runTest {
        // Given
        val syllabus = SyllabusResponseDto(
            totalTopics = 10,
            completedTopics = 5,
            percentage = 50.0,
            subjects = emptyList()
        )
        coEvery { repository.getMySyllabus() } returns Resource.Success(syllabus)

        // When
        viewModel = SyllabusOverviewViewModel(repository)

        // Then
        assertTrue(viewModel.state.value is Resource.Success)
        assertEquals(syllabus, (viewModel.state.value as Resource.Success).data)
    }

    @Test
    fun `loadSyllabus failure updates state to Error`() = runTest {
        // Given
        val errorMessage = "Network Error"
        coEvery { repository.getMySyllabus() } returns Resource.Error(errorMessage)

        // When
        viewModel = SyllabusOverviewViewModel(repository)

        // Then
        assertTrue(viewModel.state.value is Resource.Error)
        assertEquals(errorMessage, (viewModel.state.value as Resource.Error).message)
    }
}
