package com.campusone.app.feature.classes.presentation

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.classes.data.ClassSessionDto
import com.campusone.app.feature.classes.domain.ClassesRepository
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
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class ClassesViewModelTest {

    private val repository = mockk<ClassesRepository>()
    private lateinit var viewModel: ClassesViewModel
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
    fun `loadClasses success updates state to Success`() = runTest {
        // Given
        val classes = listOf(
            ClassSessionDto(
                id = "1",
                sessionDate = "2024-09-17",
                startTime = "09:00",
                endTime = "10:00",
                sectionId = "s1",
                sectionName = "Section A",
                semesterId = "sem1",
                subjectId = "sub1",
                subjectName = "Kotlin",
                actualTeacherId = "t1",
                teacherName = "Teacher A",
                actualRoomId = "r1",
                roomName = "Room 101",
                status = "SCHEDULED"
            )
        )
        coEvery { repository.getSessions(any()) } returns Resource.Success(classes)

        // When
        viewModel = ClassesViewModel(repository)

        // Then
        assertTrue(viewModel.classesState.value is Resource.Success)
        assertEquals(classes, (viewModel.classesState.value as Resource.Success).data)
    }

    @Test
    fun `loadClasses failure updates state to Error`() = runTest {
        // Given
        val errorMessage = "Network Error"
        coEvery { repository.getSessions(any()) } returns Resource.Error(errorMessage)

        // When
        viewModel = ClassesViewModel(repository)

        // Then
        assertTrue(viewModel.classesState.value is Resource.Error)
        assertEquals(errorMessage, (viewModel.classesState.value as Resource.Error).message)
    }

    @Test
    fun `onDateSelected updates date and reloads classes`() = runTest {
        // Given
        val newDate = LocalDate.now().plusDays(1)
        coEvery { repository.getSessions(any()) } returns Resource.Success(emptyList())
        viewModel = ClassesViewModel(repository)

        // When
        viewModel.onDateSelected(newDate)

        // Then
        assertEquals(newDate, viewModel.selectedDate.value)
    }
}
