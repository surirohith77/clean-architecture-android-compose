package com.rohith.cleanarchsample.presentation.user_list

/**
 * UI Events representing user interactions on the User List Screen.
 */
sealed interface UserListEvent {
    object Refresh : UserListEvent
    data class OnSearchQueryChange(val query: String) : UserListEvent
}
