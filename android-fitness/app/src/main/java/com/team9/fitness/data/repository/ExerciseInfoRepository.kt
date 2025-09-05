package com.team9.fitness.data.repository

import com.team9.fitness.data.api.ApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExerciseInfoRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun createExerciseInfo(exerciseInfo: Map<String, Any>): Result<Map<String, Any>> {
        return try {
            val response = apiService.createExerciseInfo(exerciseInfo)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "创建运动信息失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getAllExerciseInfo(): Result<Map<String, Any>> {
        return try {
            val response = apiService.getAllExerciseInfo()
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取运动信息失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getExerciseInfoById(id: Long): Result<Map<String, Any>> {
        return try {
            val response = apiService.getExerciseInfoById(id)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取运动信息失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getExerciseInfoByCategory(category: String): Result<Map<String, Any>> {
        return try {
            val response = apiService.getExerciseInfoByCategory(category)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取分类运动信息失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun searchExerciseInfo(keyword: String): Result<Map<String, Any>> {
        return try {
            val response = apiService.searchExerciseInfo(keyword)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "搜索运动信息失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getExerciseInfoCategories(): Result<Map<String, Any>> {
        return try {
            val response = apiService.getExerciseInfoCategories()
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取运动分类失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateExerciseInfo(id: Long, exerciseInfo: Map<String, Any>): Result<Map<String, Any>> {
        return try {
            val response = apiService.updateExerciseInfo(id, exerciseInfo)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val result = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(result)
            } else {
                Result.failure(Exception(response.body()?.message ?: "更新运动信息失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteExerciseInfo(id: Long): Result<Unit> {
        return try {
            val response = apiService.deleteExerciseInfo(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "删除运动信息失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
