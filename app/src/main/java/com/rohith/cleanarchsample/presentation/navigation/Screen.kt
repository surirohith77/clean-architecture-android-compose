package com.rohith.cleanarchsample.presentation.navigation

/**
 * Sealed class representing application navigation destinations.
 */
sealed class Screen(val route: String) {
    object UserList : Screen("user_list")
    object UserDetail : Screen("user_detail/{userId}") {
        fun passUserId(userId: Int): String {
            return "user_detail/$userId"
        }
    }
}
