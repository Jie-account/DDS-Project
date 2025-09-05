package com.team9.fitness.data.repository

import com.team9.fitness.data.api.ApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommentLikeRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun toggleCommentLike(userId: Long, commentId: Long): Result<Map<String, Any>> {
        return try {
            val response = apiService.toggleCommentLike(userId, commentId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "切换评论点赞状态失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getCommentLikeStatus(userId: Long, commentId: Long): Result<Map<String, Any>> {
        return try {
            val response = apiService.getCommentLikeStatus(userId, commentId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取评论点赞状态失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getCommentLikeCount(commentId: Long): Result<Map<String, Any>> {
        return try {
            val response = apiService.getCommentLikeCount(commentId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取评论点赞数量失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
