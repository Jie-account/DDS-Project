package com.team9.fitness.data.api

import com.team9.fitness.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    
    // 用户相关API
    @POST("api/user/signUp")
    suspend fun signUp(@Body request: SignUpRequest): Response<ApiResponse<User>>
    
    @POST("api/user/signIn")
    suspend fun signIn(@Body request: SignInRequest): Response<ApiResponse<User>>
    
    @GET("api/user/{id}")
    suspend fun getUserById(@Path("id") id: Long): Response<ApiResponse<User>>
    
    // 用户资料相关API
    @GET("api/user-profile/{userId}")
    suspend fun getUserProfile(@Path("userId") userId: Long): Response<ApiResponse<UserProfile>>
    
    @POST("api/user-profile/save")
    suspend fun saveUserProfile(@Body profile: UserProfile): Response<ApiResponse<UserProfile>>
    
    // 运动记录相关API
    @GET("api/exercise-records/user/{userId}")
    suspend fun getExerciseRecords(@Path("userId") userId: Long): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/exercise-records/user/{userId}/status/{status}")
    suspend fun getExerciseRecordsByStatus(@Path("userId") userId: Long, @Path("status") status: String): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/exercise-records/{id}")
    suspend fun getExerciseRecordById(@Path("id") id: Long): Response<ApiResponse<Map<String, Any>>>
    
    @POST("api/exercise-records/start")
    suspend fun startExercise(@Body record: ExerciseRecord): Response<ApiResponse<Map<String, Any>>>
    
    @POST("api/exercise-records/{recordId}/end")
    suspend fun endExercise(@Path("recordId") recordId: Long, @Body endData: Map<String, Any>): Response<ApiResponse<Map<String, Any>>>
    
    @DELETE("api/exercise-records/{id}")
    suspend fun deleteExerciseRecord(@Path("id") id: Long): Response<ApiResponse<Unit>>
    
    // 社区相关API
    @GET("api/community-posts")
    suspend fun getCommunityPosts(@Query("currentUserId") currentUserId: Long? = null): Response<ApiResponse<Map<String, Any>>>
    
    @POST("api/community-posts")
    suspend fun createCommunityPost(@Body post: CommunityPost): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/community-posts/{id}")
    suspend fun getCommunityPost(@Path("id") id: Long): Response<ApiResponse<Map<String, Any>>>
    
    @PUT("api/community-posts/{id}")
    suspend fun updateCommunityPost(@Path("id") id: Long, @Body post: CommunityPost): Response<ApiResponse<Map<String, Any>>>
    
    @DELETE("api/community-posts/{id}")
    suspend fun deleteCommunityPost(@Path("id") id: Long): Response<ApiResponse<Unit>>
    
    // 评论相关API
    @GET("api/post-comments/post/{postId}")
    suspend fun getPostComments(@Path("postId") postId: Long, @Query("currentUserId") currentUserId: Long? = null): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/post-comments/post/{postId}/count")
    suspend fun getCommentCount(@Path("postId") postId: Long): Response<ApiResponse<Map<String, Any>>>
    
    @POST("api/post-comments")
    suspend fun createPostComment(@Body comment: PostComment): Response<ApiResponse<Map<String, Any>>>
    
    // 帖子点赞相关API
    @POST("api/post-like/toggle")
    suspend fun togglePostLike(@Query("userId") userId: Long, @Query("postId") postId: Long): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/post-like/status")
    suspend fun getPostLikeStatus(@Query("userId") userId: Long, @Query("postId") postId: Long): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/post-like/count/{postId}")
    suspend fun getPostLikeCount(@Path("postId") postId: Long): Response<ApiResponse<Map<String, Any>>>
    
    // 帖子收藏相关API
    @POST("api/post-favorite/toggle")
    suspend fun togglePostFavorite(@Query("userId") userId: Long, @Query("postId") postId: Long): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/post-favorite/status")
    suspend fun getPostFavoriteStatus(@Query("userId") userId: Long, @Query("postId") postId: Long): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/post-favorite/count/{postId}")
    suspend fun getPostFavoriteCount(@Path("postId") postId: Long): Response<ApiResponse<Map<String, Any>>>
    
    // 评论点赞相关API
    @POST("api/comment-like/toggle")
    suspend fun toggleCommentLike(@Query("userId") userId: Long, @Query("commentId") commentId: Long): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/comment-like/status")
    suspend fun getCommentLikeStatus(@Query("userId") userId: Long, @Query("commentId") commentId: Long): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/comment-like/count/{commentId}")
    suspend fun getCommentLikeCount(@Path("commentId") commentId: Long): Response<ApiResponse<Map<String, Any>>>
    
    // 运动信息相关API
    @POST("api/exercise-info")
    suspend fun createExerciseInfo(@Body exerciseInfo: Map<String, Any>): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/exercise-info")
    suspend fun getAllExerciseInfo(): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/exercise-info/{id}")
    suspend fun getExerciseInfoById(@Path("id") id: Long): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/exercise-info/category/{category}")
    suspend fun getExerciseInfoByCategory(@Path("category") category: String): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/exercise-info/search")
    suspend fun searchExerciseInfo(@Query("keyword") keyword: String): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/exercise-info/categories")
    suspend fun getExerciseInfoCategories(): Response<ApiResponse<Map<String, Any>>>
    
    @PUT("api/exercise-info/{id}")
    suspend fun updateExerciseInfo(@Path("id") id: Long, @Body exerciseInfo: Map<String, Any>): Response<ApiResponse<Map<String, Any>>>
    
    @DELETE("api/exercise-info/{id}")
    suspend fun deleteExerciseInfo(@Path("id") id: Long): Response<ApiResponse<Unit>>
    
    // 饮食记录相关API
    @GET("api/diet-records/user/{userId}")
    suspend fun getDietRecords(@Path("userId") userId: Long): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/diet-records/user/{userId}/date/{date}")
    suspend fun getDietRecordsByDate(@Path("userId") userId: Long, @Path("date") date: String): Response<ApiResponse<Map<String, Any>>>
    
    @GET("api/diet-records/user/{userId}/summary/{date}")
    suspend fun getNutritionSummary(@Path("userId") userId: Long, @Path("date") date: String): Response<ApiResponse<Map<String, Any>>>
    
    @POST("api/diet-records")
    suspend fun createDietRecord(@Body record: DietRecord): Response<ApiResponse<Map<String, Any>>>
    
    @PUT("api/diet-records/{id}")
    suspend fun updateDietRecord(@Path("id") id: Long, @Body record: DietRecord): Response<ApiResponse<Map<String, Any>>>
    
    @DELETE("api/diet-records/{id}")
    suspend fun deleteDietRecord(@Path("id") id: Long): Response<ApiResponse<Unit>>
}

// 请求和响应数据类
data class SignUpRequest(
    val username: String,
    val password: String,
    val confirmPassword: String
)

data class SignInRequest(
    val username: String,
    val password: String
)

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null,
    val user: T? = null  // 添加user字段以兼容新的响应结构
)

data class PostComment(
    val id: Long = 0,
    val postId: Long = 0,
    val userId: Long = 0,
    val content: String = "",
    val likeCount: Int = 0,
    val createdAt: String = "",
    val updatedAt: String = ""
)
