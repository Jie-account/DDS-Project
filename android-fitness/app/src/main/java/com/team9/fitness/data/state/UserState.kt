package com.team9.fitness.data.state

import com.team9.fitness.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserState @Inject constructor() {
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()
    
    fun setCurrentUser(user: User?) {
        _currentUser.value = user
        _isLoggedIn.value = user != null
    }
    
    fun clearUser() {
        _currentUser.value = null
        _isLoggedIn.value = false
    }
    
    fun getCurrentUserId(): Long? {
        return _currentUser.value?.id
    }
}

