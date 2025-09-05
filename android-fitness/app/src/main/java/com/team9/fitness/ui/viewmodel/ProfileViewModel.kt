package com.team9.fitness.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.team9.fitness.data.model.UserProfile
import com.team9.fitness.data.repository.UserRepository
import com.team9.fitness.data.service.AuthService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authService: AuthService
) : ViewModel() {
    
    private val _profileState = MutableStateFlow(ProfileState())
    val profileState: StateFlow<ProfileState> = _profileState.asStateFlow()
    
    fun loadUserProfile(userId: Long) {
        viewModelScope.launch {
            _profileState.value = _profileState.value.copy(isLoading = true, errorMessage = "")
            
            userRepository.getUserProfile(userId)
                .onSuccess { profile ->
                    _profileState.value = _profileState.value.copy(
                        isLoading = false,
                        userProfile = profile,
                        errorMessage = ""
                    )
                }
                .onFailure { exception ->
                    _profileState.value = _profileState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "加载个人信息失败"
                    )
                }
        }
    }
    
    fun saveUserProfile(
        userId: Long,
        name: String,
        height: Double,
        weight: Double,
        gender: String,
        birthday: String,
        location: String,
        description: String
    ) {
        viewModelScope.launch {
            _profileState.value = _profileState.value.copy(isLoading = true, errorMessage = "")
            
            val profile = UserProfile(
                userId = userId,
                name = name,
                height = height,
                weight = weight,
                gender = gender,
                birthday = birthday,
                location = location,
                des = description
            )
            
            userRepository.saveUserProfile(profile)
                .onSuccess { savedProfile ->
                    _profileState.value = _profileState.value.copy(
                        isLoading = false,
                        userProfile = savedProfile,
                        errorMessage = ""
                    )
                    
                    // 如果用户名发生变化，更新用户状态
                    val currentUser = authService.getCurrentUser()
                    if (currentUser != null && currentUser.username != name) {
                        // 重新获取用户信息以更新用户名
                        userRepository.getUserById(currentUser.id)
                            .onSuccess { updatedUser ->
                                authService.setCurrentUser(updatedUser)
                            }
                    }
                }
                .onFailure { exception ->
                    _profileState.value = _profileState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "保存个人信息失败"
                    )
                }
        }
    }
    
    fun setErrorMessage(message: String) {
        _profileState.value = _profileState.value.copy(errorMessage = message)
    }
}

data class ProfileState(
    val isLoading: Boolean = false,
    val userProfile: UserProfile? = null,
    val errorMessage: String = ""
)

