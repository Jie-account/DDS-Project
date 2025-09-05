package com.team9.fitness.data.repository

import com.team9.fitness.data.api.ApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PostFavoriteRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun togglePostFavorite(userId: Long, postId: Long): Result<Map<String, Any>> {
        return try {
            val response = apiService.togglePostFavorite(userId, postId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "切换收藏状态失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getPostFavoriteStatus(userId: Long, postId: Long): Result<Map<String, Any>> {
        return try {
            val response = apiService.getPostFavoriteStatus(userId, postId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取收藏状态失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getPostFavoriteCount(postId: Long): Result<Map<String, Any>> {
        return try {
            val response = apiService.getPostFavoriteCount(postId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取收藏数量失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
