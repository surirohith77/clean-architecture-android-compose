package com.rohith.cleanarchsample.presentation.user_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rohith.cleanarchsample.domain.usecase.GetUsersUseCase
import com.rohith.cleanarchsample.domain.usecase.RefreshUsersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * State holder for the User List Screen, managing UI state and interacting with Domain Use Cases.
 */
@HiltViewModel
class UserListViewModel @Inject constructor(
    private val getUsersUseCase: GetUsersUseCase,
    private val refreshUsersUseCase: RefreshUsersUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    // Combine local cache flow with ViewModel UI control states
    val state: StateFlow<UserListState> = combine(
        getUsersUseCase(),
        _searchQuery,
        _isLoading,
        _error
    ) { users, query, isLoading, error ->
        val filteredUsers = if (query.isBlank()) {
            users
        } else {
            users.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.username.contains(query, ignoreCase = true) ||
                        it.email.contains(query, ignoreCase = true)
            }
        }
        UserListState(
            users = filteredUsers,
            isLoading = isLoading,
            error = error,
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserListState(isLoading = true)
    )

    init {
        refresh()
    }

    fun onEvent(event: UserListEvent) {
        when (event) {
            is UserListEvent.Refresh -> {
                refresh()
            }
            is UserListEvent.OnSearchQueryChange -> {
                _searchQuery.value = event.query
            }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            val result = refreshUsersUseCase()
            if (result.isFailure) {
                _error.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to sync data"
            }
            _isLoading.value = false
        }
    }
}
