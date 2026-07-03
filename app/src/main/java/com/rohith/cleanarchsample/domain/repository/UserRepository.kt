package com.rohith.cleanarchsample.domain.repository

import com.rohith.cleanarchsample.domain.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface defining the contracts for user-related data operations.
 * Following Clean Architecture, the domain layer defines the contract, and the
 * data layer implements it.
 */
interface UserRepository {
    /**
     * Observable flow of the list of users from the local database cache.
     */
    fun getUsers(): Flow<List<User>>

    /**
     * Observable flow of a single user's detail by ID.
     */
    fun getUserById(id: Int): Flow<User?>

    /**
     * Triggers a network refresh to fetch latest users from remote API and syncs with cache.
     * Returns a [Result] representing success or failure of the sync operation.
     */
    suspend fun refreshUsers(): Result<Unit>
}
