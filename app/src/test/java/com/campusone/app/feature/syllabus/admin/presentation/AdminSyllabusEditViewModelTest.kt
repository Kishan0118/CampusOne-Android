package com.campusone.app.feature.syllabus.admin.presentation

import androidx.lifecycle.SavedStateHandle
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.domain.AdminSyllabusRepository
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminSyllabusEditViewModelTest {

    private val repository = mockk<AdminSyllabusRepository>()
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `unit update success`() = runTest {
        val unitId = "u1"
        val title = "New Title"
        coEvery { repository.updateUnit(unitId, title) } returns Resource.Success(Unit)

        val viewModel = AdminSyllabusEditViewModel(
            repository = repository,
            savedStateHandle = SavedStateHandle(mapOf("unitId" to unitId, "initialTitle" to "Old Title"))
        )
        viewModel.onTitleChange(title)
        viewModel.submit()
        advanceUntilIdle()

        assertTrue(viewModel.result.value is Resource.Success)
    }

    @Test
    fun `duplicate unit submission prevented`() = runTest {
        val unitId = "u1"
        val title = "New Title"
        coEvery { repository.updateUnit(unitId, title) } coAnswers {
            kotlinx.coroutines.delay(1000)
            Resource.Success(Unit)
        }

        val viewModel = AdminSyllabusEditViewModel(
            repository = repository,
            savedStateHandle = SavedStateHandle(mapOf("unitId" to unitId, "initialTitle" to "Old Title"))
        )
        viewModel.onTitleChange(title)
        
        viewModel.submit()
        viewModel.submit()

        advanceUntilIdle()
        coVerify(exactly = 1) { repository.updateUnit(unitId, title) }
    }
}
