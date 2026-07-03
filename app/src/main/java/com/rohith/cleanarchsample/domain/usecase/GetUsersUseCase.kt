package com.rohith.cleanarchsample.domain.usecase

import com.rohith.cleanarchsample.domain.model.User
import com.rohith.cleanarchsample.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case to retrieve the list of users.
 * Obtains the flow from the [UserRepository].
 */
class GetUsersUseCase @Inject constructor(
    private val repository: UserRepository
) {
    operator fun invoke(): Flow<List<User>> {
        return repository.getUsers()
    }
}
