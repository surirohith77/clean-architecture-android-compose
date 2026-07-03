package com.rohith.cleanarchsample.presentation.user_list

import com.rohith.cleanarchsample.domain.model.User

/**
 * UI State representing the User List Screen.
 */
data class UserListState(
    val users: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = ""
)
