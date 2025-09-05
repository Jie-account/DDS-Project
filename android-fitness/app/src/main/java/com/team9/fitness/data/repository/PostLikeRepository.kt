package com.team9.fitness.data.repository

import com.team9.fitness.data.api.ApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PostLikeRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun togglePostLike(userId: Long, postId: Long): Result<Map<String, Any>> {
        return try {
            val response = apiService.togglePostLike(userId, postId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "切换点赞状态失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getPostLikeStatus(userId: Long, postId: Long): Result<Map<String, Any>> {
        return try {
            val response = apiService.getPostLikeStatus(userId, postId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取点赞状态失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getPostLikeCount(postId: Long): Result<Map<String, Any>> {
        return try {
            val response = apiService.getPostLikeCount(postId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取点赞数量失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
