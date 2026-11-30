package com.campusone.app.feature.academic.lifecycle.presentation.sectionchange

import androidx.lifecycle.SavedStateHandle
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.academic.lifecycle.data.dto.AcademicStateResponse
import com.campusone.app.feature.academic.lifecycle.data.dto.PromotionOperationResponse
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
class AdminSectionChangeViewModelTest {

    private val repository = mockk<AcademicLifecycleRepository>()
    private lateinit var viewModel: AdminSectionChangeViewModel
    private val testDispatcher = UnconfinedTestDispatcher()
    private val studentId = "student-123"

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() {
        viewModel = AdminSectionChangeViewModel(
            repository = repository,
            savedStateHandle = SavedStateHandle(mapOf("studentId" to studentId))
        )
    }

    @Test
    fun `loadCurrentState success updates state`() = runTest {
        val state = AcademicStateResponse("st-1", studentId, "c-1", "y-1", "sem-1", 1, "p-1", "d-1", "co-1", "sec-1", "ACTIVE", "", "", 0L)
        coEvery { repository.getStudentState(studentId) } returns Resource.Success(state)

        createViewModel()

        assertTrue(viewModel.state.value is Resource.Success)
        assertEquals(state, (viewModel.state.value as Resource.Success).data)
    }

    @Test
    fun `submit section change success updates result`() = runTest {
        val state = AcademicStateResponse("st-1", studentId, "c-1", "y-1", "sem-1", 1, "p-1", "d-1", "co-1", "sec-1", "ACTIVE", "", "", 0L)
        coEvery { repository.getStudentState(studentId) } returns Resource.Success(state)
        
        val opResponse = PromotionOperationResponse("op1", "SECTION_CHANGE", "COMPLETED", "key", "", null, emptyList())
        coEvery { repository.sectionChange(eq(studentId), any()) } returns Resource.Success(opResponse)

        createViewModel()
        viewModel.onSectionIdChange("new-sec")
        viewModel.submit()

        assertTrue(viewModel.result.value is Resource.Success)
        assertEquals("op1", (viewModel.result.value as Resource.Success).data?.operationId)
    }
}
