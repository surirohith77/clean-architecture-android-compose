package com.rohith.cleanarchsample.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rohith.cleanarchsample.presentation.user_detail.UserDetailScreen
import com.rohith.cleanarchsample.presentation.user_detail.UserDetailViewModel
import com.rohith.cleanarchsample.presentation.user_list.UserListScreen
import com.rohith.cleanarchsample.presentation.user_list.UserListViewModel

@Composable
fun Navigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = Screen.UserList.route,
        modifier = modifier
    ) {
        composable(route = Screen.UserList.route) {
            val viewModel: UserListViewModel = hiltViewModel()
            val state by viewModel.state.collectAsState()
            
            UserListScreen(
                state = state,
                onEvent = viewModel::onEvent,
                onUserClick = { userId ->
                    navController.navigate(Screen.UserDetail.passUserId(userId))
                }
            )
        }
        
        composable(
            route = Screen.UserDetail.route,
            arguments = listOf(
                navArgument("userId") {
                    type = NavType.IntType
                }
            )
        ) {
            val viewModel: UserDetailViewModel = hiltViewModel()
            val state by viewModel.state.collectAsState()
            
            UserDetailScreen(
                state = state,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
