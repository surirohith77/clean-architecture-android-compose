package com.rohith.cleanarchsample.presentation.user_detail

import com.rohith.cleanarchsample.domain.model.User

/**
 * UI State representing the User Detail Screen.
 */
data class UserDetailState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
