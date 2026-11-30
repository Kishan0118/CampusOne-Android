package com.campusone.app.feature.admin.users.presentation

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.users.data.ManagedUserDto
import com.campusone.app.feature.admin.users.data.ManagedUserPageDto
import com.campusone.app.feature.admin.users.data.UpdateUserStatusRequestDto
import com.campusone.app.feature.admin.users.domain.AdminUserProvisioningRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class AdminManagedUsersViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `loads users with active search and filters`() = runTest {
        val user = managedUser(active = true)
        val repository = mockk<AdminUserProvisioningRepository>()
        coEvery { repository.listUsers(any(), any(), any(), any(), any()) } returns Resource.Success(
            ManagedUserPageDto(listOf(user), 0, 20, 1, 1)
        )

        val viewModel = AdminManagedUsersViewModel(repository)
        advanceUntilIdle()
        viewModel.updateSearchInput(" Ada ")
        viewModel.applySearch()
        advanceUntilIdle()
        viewModel.selectRole("TEACHER")
        advanceUntilIdle()
        viewModel.selectActive(true)
        advanceUntilIdle()

        assertEquals(listOf(user), viewModel.state.value.users)
        coVerify(exactly = 1) {
            repository.listUsers("Ada", "TEACHER", true, 0, 20)
        }
    }

    @Test
    fun `suspends user and refreshes the current list`() = runTest {
        val user = managedUser(active = true)
        val suspended = managedUser(active = false)
        val repository = mockk<AdminUserProvisioningRepository>()
        coEvery { repository.listUsers(any(), any(), any(), any(), any()) } returns Resource.Success(
            ManagedUserPageDto(listOf(user), 0, 20, 1, 1)
        ) andThen Resource.Success(ManagedUserPageDto(listOf(suspended), 0, 20, 1, 1))
        coEvery {
            repository.updateUserStatus(user.id, UpdateUserStatusRequestDto(false))
        } returns Resource.Success(suspended)

        val viewModel = AdminManagedUsersViewModel(repository)
        advanceUntilIdle()
        viewModel.updateStatus(user, false)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.users.single().active)
        assertTrue(viewModel.state.value.changingStatusFor == null)
        coVerify(exactly = 1) {
            repository.updateUserStatus(user.id, UpdateUserStatusRequestDto(false))
        }
    }

    @Test
    fun `loads user details for the selected tenant user`() = runTest {
        val user = managedUser(active = true)
        val repository = mockk<AdminUserProvisioningRepository>()
        coEvery { repository.listUsers(any(), any(), any(), any(), any()) } returns Resource.Success(
            ManagedUserPageDto(emptyList(), 0, 20, 0, 0)
        )
        coEvery { repository.getUser(user.id) } returns Resource.Success(user)

        val viewModel = AdminManagedUsersViewModel(repository)
        advanceUntilIdle()
        viewModel.loadUserDetails(user.id)
        advanceUntilIdle()

        assertEquals(user, viewModel.state.value.selectedUserDetails)
        coVerify(exactly = 1) { repository.getUser(user.id) }
    }

    private fun managedUser(active: Boolean) = ManagedUserDto(
        id = "user-id",
        fullName = "Ada Teacher",
        email = "ada@example.test",
        roles = listOf("TEACHER"),
        active = active,
        createdAt = "2026-01-01T00:00:00Z"
    )

    class MainDispatcherRule : TestWatcher() {
        override fun starting(description: Description) {
            Dispatchers.setMain(StandardTestDispatcher())
        }

        override fun finished(description: Description) {
            Dispatchers.resetMain()
        }
    }
}
