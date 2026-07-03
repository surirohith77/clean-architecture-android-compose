package com.rohith.cleanarchsample.domain.usecase

import com.rohith.cleanarchsample.domain.model.User
import com.rohith.cleanarchsample.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case to retrieve a single user's details by ID.
 * Obtains the flow from the [UserRepository].
 */
class GetUserDetailUseCase @Inject constructor(
    private val repository: UserRepository
) {
    operator fun invoke(userId: Int): Flow<User?> {
        return repository.getUserById(userId)
    }
}
