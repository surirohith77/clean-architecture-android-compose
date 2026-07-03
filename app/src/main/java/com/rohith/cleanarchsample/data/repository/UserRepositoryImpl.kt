package com.rohith.cleanarchsample.data.repository

import com.rohith.cleanarchsample.data.local.UserDao
import com.rohith.cleanarchsample.data.mapper.toUser
import com.rohith.cleanarchsample.data.mapper.toUserEntity
import com.rohith.cleanarchsample.data.remote.UserApiService
import com.rohith.cleanarchsample.domain.model.User
import com.rohith.cleanarchsample.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException

/**
 * Implementation of the [UserRepository] interface.
 * Implements offline-first pattern by caching remote API data into local Room database
 * and serving cached data reactively using Coroutine Flows.
 */
class UserRepositoryImpl(
    private val apiService: UserApiService,
    private val userDao: UserDao
) : UserRepository {

    override fun getUsers(): Flow<List<User>> {
        return userDao.getUsers().map { entities ->
            entities.map { it.toUser() }
        }
    }

    override fun getUserById(id: Int): Flow<User?> {
        return userDao.getUserById(id).map { entity ->
            entity?.toUser()
        }
    }

    override suspend fun refreshUsers(): Result<Unit> {
        return try {
            val remoteUsers = apiService.getUsers()
            val entities = remoteUsers.map { it.toUserEntity() }
            userDao.clearUsers()
            userDao.insertUsers(entities)
            Result.success(Unit)
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: HttpException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
