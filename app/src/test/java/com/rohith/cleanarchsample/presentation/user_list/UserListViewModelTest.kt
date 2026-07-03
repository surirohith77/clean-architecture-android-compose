package com.rohith.cleanarchsample.presentation.user_list

import com.rohith.cleanarchsample.domain.model.User
import com.rohith.cleanarchsample.domain.usecase.GetUsersUseCase
import com.rohith.cleanarchsample.domain.usecase.RefreshUsersUseCase
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

/**
 * Unit tests for [UserListViewModel] testing reactive state combinations and events.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class UserListViewModelTest {

    private lateinit var viewModel: UserListViewModel
    private lateinit var getUsersUseCase: GetUsersUseCase
    private lateinit var refreshUsersUseCase: RefreshUsersUseCase

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getUsersUseCase = mock()
        refreshUsersUseCase = mock()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init should fetch users flow and update state with users list on success`() = runTest {
        // Arrange
        val mockUsers = listOf(
            User(
                id = 1,
                name = "Leanne Graham",
                username = "Bret",
                email = "Sincere@april.biz",
                phone = "1-770-736-8031 x56442",
                website = "hildegard.org",
                companyName = "Romaguera-Cromwell",
                city = "Gwenborough"
            )
        )
        whenever(getUsersUseCase()).thenReturn(flowOf(mockUsers))
        whenever(refreshUsersUseCase()).thenReturn(Result.success(Unit))

        // Act
        viewModel = UserListViewModel(getUsersUseCase, refreshUsersUseCase)
        val job = launch { viewModel.state.collect {} }
        
        // Assert initial state before flow collection finishes
        assertThat(viewModel.state.value.isLoading).isTrue()

        // Wait for coroutines to compile and emit
        advanceUntilIdle()

        // Assert state after refresh completes and flow emissions combine
        val state = viewModel.state.value
        assertThat(state.users).isEqualTo(mockUsers)
        assertThat(state.isLoading).isFalse()
        assertThat(state.error).isNull()
        
        job.cancel()
    }

    @Test
    fun `on search query change should filter users list in-memory`() = runTest {
        // Arrange
        val mockUsers = listOf(
            User(1, "John Doe", "john", "john@example.com", "1", "s", "c", "c"),
            User(2, "Jane Smith", "jane", "jane@example.com", "2", "s", "c", "c")
        )
        whenever(getUsersUseCase()).thenReturn(flowOf(mockUsers))
        whenever(refreshUsersUseCase()).thenReturn(Result.success(Unit))

        // Act
        viewModel = UserListViewModel(getUsersUseCase, refreshUsersUseCase)
        val job = launch { viewModel.state.collect {} }
        advanceUntilIdle()

        // Filter for "Jane"
        viewModel.onEvent(UserListEvent.OnSearchQueryChange("Jane"))
        advanceUntilIdle()

        // Assert
        val state = viewModel.state.value
        assertThat(state.users).hasSize(1)
        assertThat(state.users[0].name).isEqualTo("Jane Smith")
        assertThat(state.searchQuery).isEqualTo("Jane")
        
        job.cancel()
    }

    @Test
    fun `refresh failure should emit error state and preserve local db cache`() = runTest {
        // Arrange
        val cachedUsers = listOf(
            User(1, "John Doe", "john", "john@example.com", "1", "s", "c", "c")
        )
        whenever(getUsersUseCase()).thenReturn(flowOf(cachedUsers))
        whenever(refreshUsersUseCase()).thenReturn(Result.failure(Exception("Network error occurred")))

        // Act
        viewModel = UserListViewModel(getUsersUseCase, refreshUsersUseCase)
        val job = launch { viewModel.state.collect {} }
        advanceUntilIdle()

        // Assert
        val state = viewModel.state.value
        assertThat(state.users).isEqualTo(cachedUsers) // Cached users are still preserved in list
        assertThat(state.isLoading).isFalse()
        assertThat(state.error).isEqualTo("Network error occurred")
        
        job.cancel()
    }
}
