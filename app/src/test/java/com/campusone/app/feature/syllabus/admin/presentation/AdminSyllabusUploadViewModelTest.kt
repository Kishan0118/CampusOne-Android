package com.campusone.app.feature.syllabus.admin.presentation

import android.content.ContentResolver
import android.net.Uri
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.data.AdminSyllabusSubjectDto
import com.campusone.app.feature.syllabus.data.AdminSyllabusVersionDetailDto
import com.campusone.app.feature.syllabus.data.AdminSyllabusVersionSummaryDto
import com.campusone.app.feature.syllabus.data.PageAdminSyllabusVersionSummaryDto
import com.campusone.app.feature.syllabus.domain.AdminSyllabusRepository
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.*
import androidx.lifecycle.viewModelScope
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.ByteArrayInputStream

@OptIn(ExperimentalCoroutinesApi::class)
class AdminSyllabusUploadViewModelTest {

    private class FakeRepository(
        private val subjects: List<AdminSyllabusSubjectDto>,
        private val uploadHandler: suspend (
            String,
            ByteArray,
            String
        ) -> Resource<AdminSyllabusVersionSummaryDto> = { _, _, _ ->
            throw UnsupportedOperationException()
        }
    ) : AdminSyllabusRepository {
        var uploadCalls = 0

        override suspend fun listSubjects() = Resource.Success(subjects)

        override suspend fun uploadSyllabus(
            subjectId: String,
            fileBytes: ByteArray,
            fileName: String
        ): Resource<AdminSyllabusVersionSummaryDto> {
            uploadCalls++
            return uploadHandler(subjectId, fileBytes, fileName)
        }

        override suspend fun listVersions(
            subjectId: String?,
            status: String?,
            page: Int
        ): Resource<PageAdminSyllabusVersionSummaryDto> {
            throw UnsupportedOperationException()
        }

        override suspend fun getVersionDetails(versionId: String): Resource<AdminSyllabusVersionDetailDto> {
            throw UnsupportedOperationException()
        }

        override suspend fun publishVersion(versionId: String, reason: String?): Resource<Unit> {
            throw UnsupportedOperationException()
        }

        override suspend fun updateUnit(unitId: String, title: String): Resource<Unit> {
            throw UnsupportedOperationException()
        }

        override suspend fun updateTopic(
            topicId: String,
            title: String,
            description: String?
        ): Resource<Unit> {
            throw UnsupportedOperationException()
        }
    }

    private val contentResolver = mockk<ContentResolver>()

    @Before
    fun setUp() = Unit

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        clearAllMocks()
    }

    @Test
    fun `subjects load successfully updates state`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val subjects = listOf(AdminSyllabusSubjectDto("s1", "C1", "N1"))

        val viewModel = AdminSyllabusUploadViewModel(FakeRepository(subjects))
        advanceUntilIdle()

        assertTrue(viewModel.subjectsState.value is Resource.Success)
        assertEquals(subjects, (viewModel.subjectsState.value as Resource.Success).data)
    }

    @Test
    fun `upload successful updates result state`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val subject = AdminSyllabusSubjectDto("s1", "C1", "N1")
        val mockUri = mockk<Uri>(relaxed = true)
        val fileName = "test.pdf"
        val bytes = "pdf content".toByteArray()
        
        every { contentResolver.openInputStream(any()) } returns ByteArrayInputStream(bytes)
        
        val summary = AdminSyllabusVersionSummaryDto(
            versionId = "v1", subjectId = "s1", subjectCode = "C1", subjectName = "N1",
            versionNumber = 1, status = "DRAFT", createdAt = ""
        )
        val repository = FakeRepository(
            subjects = listOf(subject),
            uploadHandler = { _, _, _ -> Resource.Success(summary) }
        )

        val viewModel = AdminSyllabusUploadViewModel(repository)
        advanceUntilIdle()
        viewModel.onSubjectSelected(subject)
        viewModel.onFileSelected(mockUri, fileName, 100L)
        
        viewModel.upload(contentResolver)
        advanceUntilIdle()

        assertTrue(viewModel.uploadResult.value is Resource.Success)
        assertEquals("v1", (viewModel.uploadResult.value as Resource.Success).data?.versionId)
    }

    @Test
    fun `duplicate upload submission results in exactly ONE repository call`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val subject = AdminSyllabusSubjectDto("s1", "C1", "N1")
        val repositoryCallStarted = CompletableDeferred<Unit>()
        val repositoryResult = CompletableDeferred<Resource<AdminSyllabusVersionSummaryDto>>()
        val repository = FakeRepository(
            subjects = listOf(subject),
            uploadHandler = { _, _, _ ->
                repositoryCallStarted.complete(Unit)
                repositoryResult.await()
            }
        )
        val mockUri = mockk<Uri>(relaxed = true)
        val bytes = "pdf content".toByteArray()

        every { contentResolver.openInputStream(any()) } returns ByteArrayInputStream(bytes)

        val viewModel = AdminSyllabusUploadViewModel(repository)
        advanceUntilIdle()
        viewModel.onSubjectSelected(subject)
        viewModel.onFileSelected(mockUri, "test.pdf", 100L)

        // Trigger first upload
        viewModel.upload(contentResolver)
        runCurrent()
        assertTrue(repositoryCallStarted.isCompleted)
        assertEquals(1, repository.uploadCalls)
        
        // Trigger second upload while first is in progress
        viewModel.upload(contentResolver)
        runCurrent()

        assertEquals(1, repository.uploadCalls)

        repositoryResult.complete(
            Resource.Success(
                AdminSyllabusVersionSummaryDto(
                    versionId = "v1",
                    subjectId = "s1",
                    subjectCode = "C1",
                    subjectName = "N1",
                    versionNumber = 1,
                    status = "DRAFT",
                    createdAt = ""
                )
            )
        )
        runCurrent()
        assertTrue(!viewModel.isUploading.value)
        viewModel.viewModelScope.cancel()
        advanceUntilIdle()
    }
}
