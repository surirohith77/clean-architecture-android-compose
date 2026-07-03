package com.rohith.cleanarchsample.data.repository

import com.rohith.cleanarchsample.data.local.UserDao
import com.rohith.cleanarchsample.data.local.entity.UserEntity
import com.rohith.cleanarchsample.data.remote.UserApiService
import com.rohith.cleanarchsample.data.remote.dto.AddressDto
import com.rohith.cleanarchsample.data.remote.dto.CompanyDto
import com.rohith.cleanarchsample.data.remote.dto.GeoDto
import com.rohith.cleanarchsample.data.remote.dto.UserDto
import com.rohith.cleanarchsample.domain.repository.UserRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.io.IOException

/**
 * Unit tests for [UserRepositoryImpl].
 */
class UserRepositoryImplTest {

    private lateinit var repository: UserRepository
    private lateinit var apiService: UserApiService
    private lateinit var userDao: UserDao

    @Before
    fun setUp() {
        apiService = mock()
        userDao = mock()
        repository = UserRepositoryImpl(apiService, userDao)
    }

    @Test
    fun `getUsers should return mapped domain users from db flow`() = runTest {
        // Arrange
        val dbEntities = listOf(
            UserEntity(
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
        whenever(userDao.getUsers()).thenReturn(flowOf(dbEntities))

        // Act
        val result = repository.getUsers().first()

        // Assert
        assertThat(result).hasSize(1)
        assertThat(result[0].id).isEqualTo(1)
        assertThat(result[0].name).isEqualTo("Leanne Graham")
        assertThat(result[0].companyName).isEqualTo("Romaguera-Cromwell")
    }

    @Test
    fun `refreshUsers on success should clear cache and insert new entities`() = runTest {
        // Arrange
        val remoteDtos = listOf(
            UserDto(
                id = 1,
                name = "Leanne Graham",
                username = "Bret",
                email = "Sincere@april.biz",
                address = AddressDto("Kulas Light", "Apt. 556", "Gwenborough", "92998-3874", GeoDto("-37.3159", "81.1496")),
                phone = "1-770-736-8031 x56442",
                website = "hildegard.org",
                company = CompanyDto("Romaguera-Cromwell", "Multi-layered client-server neural-net", "bs")
            )
        )
        whenever(apiService.getUsers()).thenReturn(remoteDtos)

        // Act
        val result = repository.refreshUsers()

        // Assert
        verify(userDao, times(1)).clearUsers()
        verify(userDao, times(1)).insertUsers(any())
        assertThat(result.isSuccess).isTrue()
    }

    @Test
    fun `refreshUsers on network failure should return failure Result`() = runTest {
        // Arrange
        whenever(apiService.getUsers()).thenAnswer { throw IOException("No internet connection") }

        // Act
        val result = repository.refreshUsers()

        // Assert
        verify(userDao, times(0)).clearUsers()
        verify(userDao, times(0)).insertUsers(any())
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(IOException::class.java)
        assertThat(result.exceptionOrNull()?.message).isEqualTo("No internet connection")
    }
}
