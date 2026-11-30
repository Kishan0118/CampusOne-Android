package com.campusone.app.feature.academic.lifecycle.presentation.correction

import androidx.lifecycle.SavedStateHandle
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.academic.lifecycle.data.dto.AcademicStateResponse
import com.campusone.app.feature.academic.lifecycle.data.dto.PromotionOperationResponse
import com.campusone.app.feature.academic.lifecycle.domain.repository.AcademicLifecycleRepository
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.coVerify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminCorrectionViewModelTest {

    private val repository = mockk<AcademicLifecycleRepository>()
    private lateinit var viewModel: AdminCorrectionViewModel
    private val testDispatcher = UnconfinedTestDispatcher()
    private val studentId = "student-123"
    private val historyId = "hist-456"

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() {
        viewModel = AdminCorrectionViewModel(
            repository = repository,
            savedStateHandle = SavedStateHandle(mapOf("studentId" to studentId, "historyId" to historyId))
        )
    }

    @Test
    fun `loadCurrentState success updates state`() = runTest {
        val state = AcademicStateResponse("st-1", studentId, "c-1", "y-1", "sem-1", 1, "p-1", "d-1", "co-1", "sec-1", "ACTIVE", "", "", 0L)
        coEvery { repository.getStudentState(studentId) } returns Resource.Success(state)

        createViewModel()

        assertTrue(viewModel.state.value is Resource.Success)
    }

    @Test
    fun `submit correction sends correct historyId`() = runTest {
        val state = AcademicStateResponse("st-1", studentId, "c-1", "y-1", "sem-1", 1, "p-1", "d-1", "co-1", "sec-1", "ACTIVE", "", "", 0L)
        coEvery { repository.getStudentState(studentId) } returns Resource.Success(state)
        
        val opResponse = PromotionOperationResponse("op1", "CORRECTION", "COMPLETED", "key", "", null, emptyList())
        coEvery { repository.correction(eq(studentId), any()) } returns Resource.Success(opResponse)

        createViewModel()
        viewModel.submit()

        coVerify {
            repository.correction(
                studentId = studentId,
                request = match { it.historyId == historyId }
            )
        }
        assertTrue(viewModel.result.value is Resource.Success)
    }
}
