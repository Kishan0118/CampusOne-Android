package com.campusone.app.feature.syllabus.admin.presentation

import androidx.lifecycle.SavedStateHandle
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.data.AdminSyllabusVersionDetailDto
import com.campusone.app.feature.syllabus.domain.AdminSyllabusRepository
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminSyllabusVersionDetailsViewModelTest {

    private val repository = mockk<AdminSyllabusRepository>()
    private val testDispatcher = StandardTestDispatcher()
    private val versionId = "v1"
    private lateinit var viewModel: AdminSyllabusVersionDetailsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    private fun createViewModel() {
        viewModel = AdminSyllabusVersionDetailsViewModel(
            repository = repository,
            savedStateHandle = SavedStateHandle(mapOf("versionId" to versionId))
        )
    }

    @Test
    fun `loadDetails success updates state`() = runTest {
        val detail = AdminSyllabusVersionDetailDto(
            versionId = versionId, subjectId = "s1", subjectCode = "S1", subjectName = "Sub1",
            versionNumber = 1, status = "DRAFT", createdAt = "", units = emptyList()
        )
        coEvery { repository.getVersionDetails(versionId) } returns Resource.Success(detail)

        createViewModel()
        advanceUntilIdle()

        assertTrue(viewModel.state.value is Resource.Success)
    }

    @Test
    fun `publish success reloads details`() = runTest {
        val detail = AdminSyllabusVersionDetailDto(
            versionId = versionId, subjectId = "s1", subjectCode = "S1", subjectName = "Sub1",
            versionNumber = 1, status = "DRAFT", createdAt = "", units = emptyList()
        )
        coEvery { repository.getVersionDetails(versionId) } returns Resource.Success(detail)
        coEvery { repository.publishVersion(versionId, any()) } returns Resource.Success(Unit)

        createViewModel()
        advanceUntilIdle()
        
        viewModel.publish("Ready")
        advanceUntilIdle()

        assertTrue(viewModel.mutationResult.value is Resource.Success)
        coVerify(exactly = 2) { repository.getVersionDetails(versionId) }
    }

    @Test
    fun `duplicate publish submission prevented`() = runTest {
        val detail = AdminSyllabusVersionDetailDto(
            versionId = versionId, subjectId = "s1", subjectCode = "S1", subjectName = "Sub1",
            versionNumber = 1, status = "DRAFT", createdAt = "", units = emptyList()
        )
        coEvery { repository.getVersionDetails(versionId) } returns Resource.Success(detail)
        
        coEvery { repository.publishVersion(versionId, any()) } coAnswers {
            kotlinx.coroutines.delay(1000)
            Resource.Success(Unit)
        }

        createViewModel()
        advanceUntilIdle()
        
        viewModel.publish("One")
        viewModel.publish("Two")

        advanceUntilIdle()
        coVerify(exactly = 1) { repository.publishVersion(versionId, any()) }
    }
}
