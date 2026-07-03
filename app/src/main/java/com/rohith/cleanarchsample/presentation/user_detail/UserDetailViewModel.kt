package com.rohith.cleanarchsample.presentation.user_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rohith.cleanarchsample.domain.usecase.GetUserDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * State holder for the User Detail Screen.
 * Leverages [SavedStateHandle] to retrieve navigation arguments injected by Hilt.
 */
@HiltViewModel
class UserDetailViewModel @Inject constructor(
    private val getUserDetailUseCase: GetUserDetailUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(UserDetailState(isLoading = true))
    val state: StateFlow<UserDetailState> = _state.asStateFlow()

    init {
        // Hilt maps the navigation argument automatically into SavedStateHandle
        savedStateHandle.get<Int>("userId")?.let { userId ->
            getUserDetail(userId)
        } ?: run {
            _state.update {
                it.copy(
                    isLoading = false,
                    error = "User ID not found"
                )
            }
        }
    }

    private fun getUserDetail(userId: Int) {
        getUserDetailUseCase(userId)
            .onEach { user ->
                if (user != null) {
                    _state.value = UserDetailState(user = user, isLoading = false)
                } else {
                    _state.value = UserDetailState(
                        error = "User details not found",
                        isLoading = false
                    )
                }
            }
            .launchIn(viewModelScope)
    }
}
