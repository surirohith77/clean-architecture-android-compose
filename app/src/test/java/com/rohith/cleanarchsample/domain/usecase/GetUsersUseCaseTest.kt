package com.rohith.cleanarchsample.domain.usecase

import com.rohith.cleanarchsample.domain.model.User
import com.rohith.cleanarchsample.domain.repository.UserRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

/**
 * Unit tests for [GetUsersUseCase].
 */
class GetUsersUseCaseTest {

    private lateinit var getUsersUseCase: GetUsersUseCase
    private lateinit var repository: UserRepository

    @Before
    fun setUp() {
        repository = mock()
        getUsersUseCase = GetUsersUseCase(repository)
    }

    @Test
    fun `invoke should return users flow from repository`() = runTest {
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
            ),
            User(
                id = 2,
                name = "Ervin Howell",
                username = "Antonette",
                email = "Shanna@melissa.tv",
                phone = "010-692-6593 x09125",
                website = "anastasia.net",
                companyName = "Deckow-Crist",
                city = "Wisokyburgh"
            )
        )
        whenever(repository.getUsers()).thenReturn(flowOf(mockUsers))

        // Act
        val result = getUsersUseCase().first()

        // Assert
        assertThat(result).isEqualTo(mockUsers)
        assertThat(result).hasSize(2)
        assertThat(result[0].name).isEqualTo("Leanne Graham")
    }
}
