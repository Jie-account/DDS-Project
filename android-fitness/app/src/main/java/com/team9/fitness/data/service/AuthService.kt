package com.team9.fitness.data.service

import com.team9.fitness.data.model.User
import com.team9.fitness.data.repository.UserRepository
import com.team9.fitness.data.state.UserState
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthService @Inject constructor(
    private val userRepository: UserRepository,
    private val userState: UserState
) {
    suspend fun signUp(username: String, password: String, confirmPassword: String): Result<User> {
        return try {
            val result = userRepository.signUp(username, password, confirmPassword)
            if (result.isSuccess) {
                val user = result.getOrNull()
                if (user != null) {
                    userState.setCurrentUser(user)
                }
            }
            result
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun signIn(username: String, password: String): Result<User> {
        return try {
            val result = userRepository.signIn(username, password)
            if (result.isSuccess) {
                val user = result.getOrNull()
                if (user != null) {
                    userState.setCurrentUser(user)
                }
            }
            result
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun signOut() {
        userState.clearUser()
    }
    
    fun getCurrentUser(): User? {
        return userState.currentUser.value
    }
    
    fun getCurrentUserId(): Long? {
        return userState.getCurrentUserId()
    }
    
    fun setCurrentUser(user: User) {
        userState.setCurrentUser(user)
    }
}
