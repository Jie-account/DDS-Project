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
                val responseBody = response.body()
                val user = when {
                    // 新结构：直接返回user字段
                    responseBody?.user != null -> {
                        if (responseBody.user is Map<*, *>) {
                            @Suppress("UNCHECKED_CAST")
                            mapToUser(responseBody.user as Map<String, Any>)
                        } else {
                            responseBody.user as? User ?: User()
                        }
                    }
                    // 兼容旧结构：data字段中包含user
                    responseBody?.data is Map<*, *> -> {
                        @Suppress("UNCHECKED_CAST")
                        val dataMap = responseBody.data as Map<String, Any>
                        if (dataMap.containsKey("user")) {
                            @Suppress("UNCHECKED_CAST")
                            val userMap = dataMap["user"] as? Map<String, Any>
                            mapToUser(userMap ?: emptyMap())
                        } else {
                            User()
                        }
                    }
                    else -> User()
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
                val responseBody = response.body()
                val user = when {
                    // 新结构：直接返回user字段
                    responseBody?.user != null -> {
                        if (responseBody.user is Map<*, *>) {
                            @Suppress("UNCHECKED_CAST")
                            mapToUser(responseBody.user as Map<String, Any>)
                        } else {
                            responseBody.user as? User ?: User()
                        }
                    }
                    // 兼容旧结构：data字段中包含user
                    responseBody?.data is Map<*, *> -> {
                        @Suppress("UNCHECKED_CAST")
                        val dataMap = responseBody.data as Map<String, Any>
                        if (dataMap.containsKey("user")) {
                            @Suppress("UNCHECKED_CAST")
                            val userMap = dataMap["user"] as? Map<String, Any>
                            mapToUser(userMap ?: emptyMap())
                        } else {
                            User()
                        }
                    }
                    else -> User()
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
