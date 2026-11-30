package com.campusone.app.feature.notices.presentation

import androidx.lifecycle.SavedStateHandle
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.notices.data.NoticeDto
import com.campusone.app.feature.notices.domain.NoticeRepository
import com.campusone.app.feature.profile.domain.ProfileRepository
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
class NoticeDetailsViewModelTest {

    private val repository = mockk<NoticeRepository>()
    private val profileRepository = mockk<ProfileRepository>()
    private lateinit var viewModel: NoticeDetailsViewModel
    private val testDispatcher = UnconfinedTestDispatcher()
    private val noticeId = "notice-123"

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        coEvery { profileRepository.getProfile() } returns Resource.Loading()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() {
        viewModel = NoticeDetailsViewModel(
            repository = repository,
            profileRepository = profileRepository,
            savedStateHandle = SavedStateHandle(mapOf("noticeId" to noticeId))
        )
    }

    @Test
    fun `loadNotice success updates state`() = runTest {
        val notice = NoticeDto(id = noticeId, title = "Title", content = "Content", category = "GENERAL", isImportant = false, status = "PUBLISHED", publisherName = "Admin", createdAt = "2024-09-19")
        coEvery { repository.getNotice(noticeId) } returns Resource.Success(notice)

        createViewModel()

        assertTrue(viewModel.state.value is Resource.Success)
        assertEquals(notice, (viewModel.state.value as Resource.Success).data)
    }

    @Test
    fun `loadNotice failure updates state`() = runTest {
        coEvery { repository.getNotice(noticeId) } returns Resource.Error("Error")

        createViewModel()

        assertTrue(viewModel.state.value is Resource.Error)
    }
}
