package com.rohith.cleanarchsample.domain.usecase

import com.rohith.cleanarchsample.domain.repository.UserRepository
import javax.inject.Inject

/**
 * Use case to trigger a refresh of users from the remote data source.
 * It coordinates with the [UserRepository] to update the local database cache.
 */
class RefreshUsersUseCase @Inject constructor(
    private val repository: UserRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return repository.refreshUsers()
    }
}
