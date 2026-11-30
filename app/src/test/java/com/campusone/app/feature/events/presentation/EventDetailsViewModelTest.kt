package com.campusone.app.feature.events.presentation

import androidx.lifecycle.SavedStateHandle
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.events.data.EventDto
import com.campusone.app.feature.events.data.RegistrationResponseDto
import com.campusone.app.feature.events.domain.EventRepository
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
class EventDetailsViewModelTest {

    private val repository = mockk<EventRepository>()
    private val profileRepository = mockk<ProfileRepository>()
    private lateinit var viewModel: EventDetailsViewModel
    private val testDispatcher = UnconfinedTestDispatcher()
    private val eventId = "event-123"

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
        viewModel = EventDetailsViewModel(
            repository = repository,
            profileRepository = profileRepository,
            savedStateHandle = SavedStateHandle(mapOf("eventId" to eventId))
        )
    }

    @Test
    fun `loadEvent success updates state`() = runTest {
        val event = EventDto(id = eventId, title = "Event", description = "", venueName = "Venue", capacity = 100, regOpenTime = "", regCloseTime = "", startTime = "", endTime = "", status = "PUBLISHED")
        coEvery { repository.getEvent(eventId) } returns Resource.Success(event)

        createViewModel()

        assertTrue(viewModel.state.value is Resource.Success)
        assertEquals(event, (viewModel.state.value as Resource.Success).data)
    }

    @Test
    fun `register success updates mutationResult`() = runTest {
        val event = EventDto(id = eventId, title = "Event", description = "", venueName = "Venue", capacity = 100, regOpenTime = "", regCloseTime = "", startTime = "", endTime = "", status = "PUBLISHED")
        coEvery { repository.getEvent(eventId) } returns Resource.Success(event)
        coEvery { repository.register(eventId) } returns Resource.Success(RegistrationResponseDto(id = "reg-1", eventId = eventId, status = "CONFIRMED", createdAt = ""))

        createViewModel()
        viewModel.register()

        assertTrue(viewModel.mutationResult.value is Resource.Success)
    }
}
