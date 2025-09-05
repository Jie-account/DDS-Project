package com.team9.fitness.data.repository

import com.team9.fitness.data.api.ApiService
import com.team9.fitness.data.model.CommunityPost
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommunityRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getCommunityPosts(currentUserId: Long? = null): Result<List<CommunityPost>> {
        return try {
            val response = apiService.getCommunityPosts(currentUserId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val posts = if (data is Map<*, *> && data.containsKey("posts")) {
                    // 处理嵌套数据结构: data.data.posts
                    @Suppress("UNCHECKED_CAST")
                    (data["posts"] as? List<Map<String, Any>>)?.map { postMap ->
                        mapToCommunityPost(postMap)
                    } ?: emptyList()
                } else {
                    emptyList()
                }
                Result.success(posts)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取社区帖子失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun createCommunityPost(post: CommunityPost): Result<CommunityPost> {
        return try {
            val response = apiService.createCommunityPost(post)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val resultPost = if (data is Map<*, *>) {
                    mapToCommunityPost(data)
                } else {
                    CommunityPost()
                }
                Result.success(resultPost)
            } else {
                Result.failure(Exception(response.body()?.message ?: "创建帖子失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getCommunityPost(id: Long): Result<CommunityPost> {
        return try {
            val response = apiService.getCommunityPost(id)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val post = if (data is Map<*, *>) {
                    mapToCommunityPost(data)
                } else {
                    CommunityPost()
                }
                Result.success(post)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取帖子失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateCommunityPost(id: Long, post: CommunityPost): Result<CommunityPost> {
        return try {
            val response = apiService.updateCommunityPost(id, post)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val resultPost = if (data is Map<*, *>) {
                    mapToCommunityPost(data)
                } else {
                    CommunityPost()
                }
                Result.success(resultPost)
            } else {
                Result.failure(Exception(response.body()?.message ?: "更新帖子失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteCommunityPost(id: Long): Result<Unit> {
        return try {
            val response = apiService.deleteCommunityPost(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "删除帖子失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getPostComments(postId: Long, currentUserId: Long? = null): Result<List<Map<String, Any>>> {
        return try {
            val response = apiService.getPostComments(postId, currentUserId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val comments = if (data is Map<*, *> && data.containsKey("comments")) {
                    // 处理嵌套数据结构: data.data.comments
                    @Suppress("UNCHECKED_CAST")
                    (data["comments"] as? List<Map<String, Any>>) ?: emptyList()
                } else {
                    emptyList()
                }
                Result.success(comments)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取评论失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getCommentCount(postId: Long): Result<Map<String, Any>> {
        return try {
            val response = apiService.getCommentCount(postId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取评论数量失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun createPostComment(comment: Map<String, Any>): Result<Map<String, Any>> {
        return try {
            val response = apiService.createPostComment(comment)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "创建评论失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun mapToCommunityPost(map: Map<String, Any>): CommunityPost {
        return CommunityPost(
            id = (map["id"] as? Number)?.toLong() ?: 0L,
            userId = (map["userId"] as? Number)?.toLong() ?: 0L,
            title = map["title"] as? String ?: "",
            content = map["content"] as? String ?: "",
            likeCount = (map["likeCount"] as? Number)?.toInt() ?: 0,
            commentCount = (map["commentCount"] as? Number)?.toInt() ?: 0,
            favoriteCount = (map["favoriteCount"] as? Number)?.toInt() ?: 0,
            isLiked = map["isLiked"] as? Boolean ?: false,
            isFavorited = map["isFavorited"] as? Boolean ?: false,
            createdAt = map["createdAt"] as? String ?: "",
            updatedAt = map["updatedAt"] as? String ?: ""
        )
    }
}
