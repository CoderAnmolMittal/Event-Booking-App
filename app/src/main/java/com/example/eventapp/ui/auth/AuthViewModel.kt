package com.example.eventapp.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventapp.data.model.UserProfile
import com.example.eventapp.data.repository.AuthRepository
import com.example.eventapp.ui.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<UiState<UserProfile>>(UiState.Idle)
    val authState: StateFlow<UiState<UserProfile>> = _authState

    fun signInWithGoogle(idToken: String) {
        android.util.Log.d("AuthViewModel", "signInWithGoogle called with token length: ${idToken.length}")
        if (idToken.isBlank()) {
            android.util.Log.e("AuthViewModel", "ID token is blank!")
            _authState.value = UiState.Error("Failed to get authentication token. Please try again.")
            return
        }
        _authState.value = UiState.Loading
        viewModelScope.launch {
            runCatching {
                android.util.Log.d("AuthViewModel", "Calling authRepository.signInWithGoogle...")
                authRepository.signInWithGoogle(idToken)
            }.onSuccess { user ->
                android.util.Log.d("AuthViewModel", "Sign-in successful! User: ${user.email}, Role: ${user.role}")
                _authState.value = UiState.Success(user)
            }.onFailure { ex ->
                android.util.Log.e("AuthViewModel", "Sign-in failed: ${ex.message}", ex)
                _authState.value = UiState.Error(ex.message ?: "Sign-in failed. Please try again.")
            }
        }
    }

    fun bootstrapExistingSession() {
        // Only bootstrap if we're in Idle state (not already loading or have a result)
        if (_authState.value is UiState.Idle) {
            viewModelScope.launch {
                val profile = authRepository.getExistingProfile()
                if (profile != null) {
                    _authState.value = UiState.Success(profile)
                }
            }
        }
    }
}
