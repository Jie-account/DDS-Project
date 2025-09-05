package com.team9.fitness.data.repository

import com.team9.fitness.data.api.ApiService
import com.team9.fitness.data.model.User
import com.team9.fitness.data.model.UserProfile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun signUp(username: String, password: String, confirmPassword: String): Result<User> {
        return try {
            val response = apiService.signUp(
                com.team9.fitness.data.api.SignUpRequest(
                    username = username,
                    password = password,
                    confirmPassword = confirmPassword
                )
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val user = if (data is Map<*, *> && data.containsKey("user")) {
                    // 处理嵌套数据结构: data.data.user
                    @Suppress("UNCHECKED_CAST")
                    val userMap = data["user"] as? Map<String, Any>
                    mapToUser(userMap ?: emptyMap())
                } else {
                    User()
                }
                Result.success(user)
            } else {
                Result.failure(Exception(response.body()?.message ?: "注册失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun signIn(username: String, password: String): Result<User> {
        return try {
            val response = apiService.signIn(
                com.team9.fitness.data.api.SignInRequest(
                    username = username,
                    password = password
                )
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val user = if (data is Map<*, *> && data.containsKey("user")) {
                    // 处理嵌套数据结构: data.data.user
                    @Suppress("UNCHECKED_CAST")
                    val userMap = data["user"] as? Map<String, Any>
                    mapToUser(userMap ?: emptyMap())
                } else {
                    User()
                }
                Result.success(user)
            } else {
                Result.failure(Exception(response.body()?.message ?: "登录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getUserProfile(userId: Long): Result<UserProfile> {
        return try {
            val response = apiService.getUserProfile(userId)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: UserProfile())
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取用户资料失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun saveUserProfile(profile: UserProfile): Result<UserProfile> {
        return try {
            val response = apiService.saveUserProfile(profile)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: UserProfile())
            } else {
                Result.failure(Exception(response.body()?.message ?: "保存用户资料失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getUserById(id: Long): Result<User> {
        return try {
            val response = apiService.getUserById(id)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val user = if (data is Map<*, *>) {
                    @Suppress("UNCHECKED_CAST")
                    mapToUser(data as Map<String, Any>)
                } else {
                    User()
                }
                Result.success(user)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取用户信息失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun mapToUser(map: Map<String, Any>): User {
        return User(
            id = (map["id"] as? Number)?.toLong() ?: 0L,
            username = map["username"] as? String ?: "",
            createTime = map["createTime"] as? String ?: "",
            updateTime = map["updateTime"] as? String ?: ""
        )
    }
}
