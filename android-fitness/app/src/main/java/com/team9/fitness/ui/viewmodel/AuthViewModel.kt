package com.team9.fitness.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.team9.fitness.data.service.AuthService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authService: AuthService
) : ViewModel() {
    
    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    fun signUp(username: String, password: String, confirmPassword: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, errorMessage = "")
            
            authService.signUp(username, password, confirmPassword)
                .onSuccess {
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        isSuccess = true,
                        errorMessage = ""
                    )
                }
                .onFailure { exception ->
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        isSuccess = false,
                        errorMessage = exception.message ?: "注册失败"
                    )
                }
        }
    }
    
    fun signIn(username: String, password: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, errorMessage = "")
            
            authService.signIn(username, password)
                .onSuccess {
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        isSuccess = true,
                        errorMessage = ""
                    )
                }
                .onFailure { exception ->
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        isSuccess = false,
                        errorMessage = exception.message ?: "登录失败"
                    )
                }
        }
    }
    
    fun setErrorMessage(message: String) {
        _authState.value = _authState.value.copy(errorMessage = message)
    }
    
    fun clearState() {
        _authState.value = AuthState()
    }
}

data class AuthState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String = ""
)

