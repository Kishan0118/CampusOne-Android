package com.campusone.app.feature.academic.lifecycle.presentation.bulk

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.academic.lifecycle.data.dto.*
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
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class AdminBulkPromotionViewModelTest {

    private val repository = mockk<AcademicLifecycleRepository>()
    private lateinit var viewModel: AdminBulkPromotionViewModel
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
    fun `search success updates searchState`() = runTest {
        val page = PageAdminStudentSummary(content = emptyList(), totalElements = 0, totalPages = 0, size = 20, number = 0)
        coEvery { repository.searchStudents(any(), any(), any(), any(), any()) } returns Resource.Success(page)

        viewModel = AdminBulkPromotionViewModel(repository)

        assertTrue(viewModel.searchState.value is Resource.Success)
    }

    @Test
    fun `toggleStudentSelection updates selectedStudents`() = runTest {
        coEvery { repository.searchStudents(any(), any(), any(), any(), any()) } returns Resource.Success(mockk())
        viewModel = AdminBulkPromotionViewModel(repository)
        val student = AdminStudentSummaryResponse("s1", "Student", "E1", "sec1", "Sec A", "p1", "Prog", "sem1", 1)

        viewModel.toggleStudentSelection(student)
        assertTrue(viewModel.selectedStudents.value.contains(student))

        viewModel.toggleStudentSelection(student)
        assertTrue(viewModel.selectedStudents.value.isEmpty())
    }

    @Test
    fun `submitBulkPromotion success updates submissionResult`() = runTest {
        coEvery { repository.searchStudents(any(), any(), any(), any(), any()) } returns Resource.Success(mockk())
        viewModel = AdminBulkPromotionViewModel(repository)
        val student = AdminStudentSummaryResponse("s1", "Student", "E1", "sec1", "Sec A", "p1", "Prog", "sem1", 1)
        viewModel.toggleStudentSelection(student)

        val state = AcademicStateResponse("state1", "s1", "c1", "y1", "sem1", 1, "p1", "d1", "co1", "sec1", "ACTIVE", "", "", 0L)
        coEvery { repository.getStudentState("s1") } returns Resource.Success(state)
        
        val opResponse = PromotionOperationResponse("op1", "BULK", "COMPLETED", "key", "", null, emptyList())
        coEvery { repository.bulkPromote(any()) } returns Resource.Success(opResponse)

        viewModel.submitBulkPromotion("Reason")

        assertTrue(viewModel.submissionResult.value is Resource.Success)
        assertEquals("op1", (viewModel.submissionResult.value as Resource.Success).data?.operationId)
    }
}
