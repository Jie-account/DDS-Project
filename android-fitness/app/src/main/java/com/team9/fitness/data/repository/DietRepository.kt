package com.team9.fitness.data.repository

import com.team9.fitness.data.api.ApiService
import com.team9.fitness.data.model.DietRecord
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DietRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getDietRecords(userId: Long): Result<List<DietRecord>> {
        return try {
            val response = apiService.getDietRecords(userId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val records = if (data is Map<*, *> && data.containsKey("records")) {
                    // 处理嵌套数据结构: data.data.records
                    @Suppress("UNCHECKED_CAST")
                    (data["records"] as? List<Map<String, Any>>)?.map { recordMap ->
                        mapToDietRecord(recordMap)
                    } ?: emptyList()
                } else {
                    emptyList()
                }
                Result.success(records)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取饮食记录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getDietRecordsByDate(userId: Long, date: String): Result<List<DietRecord>> {
        return try {
            val response = apiService.getDietRecordsByDate(userId, date)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val records = if (data is Map<*, *> && data.containsKey("records")) {
                    // 处理嵌套数据结构: data.data.records
                    @Suppress("UNCHECKED_CAST")
                    (data["records"] as? List<Map<String, Any>>)?.map { recordMap ->
                        mapToDietRecord(recordMap)
                    } ?: emptyList()
                } else {
                    emptyList()
                }
                Result.success(records)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取饮食记录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getNutritionSummary(userId: Long, date: String): Result<Map<String, Any>> {
        return try {
            val response = apiService.getNutritionSummary(userId, date)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val summary = if (data is Map<*, *>) {
                    data
                } else {
                    emptyMap()
                }
                Result.success(summary)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取营养汇总失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun createDietRecord(record: DietRecord): Result<DietRecord> {
        return try {
            val response = apiService.createDietRecord(record)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val resultRecord = if (data is Map<*, *>) {
                    mapToDietRecord(data)
                } else {
                    DietRecord()
                }
                Result.success(resultRecord)
            } else {
                Result.failure(Exception(response.body()?.message ?: "创建饮食记录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateDietRecord(id: Long, record: DietRecord): Result<DietRecord> {
        return try {
            val response = apiService.updateDietRecord(id, record)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val resultRecord = if (data is Map<*, *>) {
                    mapToDietRecord(data)
                } else {
                    DietRecord()
                }
                Result.success(resultRecord)
            } else {
                Result.failure(Exception(response.body()?.message ?: "更新饮食记录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteDietRecord(id: Long): Result<Unit> {
        return try {
            val response = apiService.deleteDietRecord(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "删除饮食记录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun mapToDietRecord(map: Map<String, Any>): DietRecord {
        return DietRecord(
            id = (map["id"] as? Number)?.toLong() ?: 0L,
            userId = (map["userId"] as? Number)?.toLong() ?: 0L,
            foodId = (map["foodId"] as? Number)?.toLong() ?: 0L,
            foodName = map["foodName"] as? String ?: "",
            amount = (map["amount"] as? Number)?.toDouble() ?: 0.0,
            totalCalories = (map["totalCalories"] as? Number)?.toDouble() ?: 0.0,
            totalCarbohydrates = (map["totalCarbohydrates"] as? Number)?.toDouble() ?: 0.0,
            totalProtein = (map["totalProtein"] as? Number)?.toDouble() ?: 0.0,
            totalFat = (map["totalFat"] as? Number)?.toDouble() ?: 0.0,
            mealTime = map["mealTime"] as? String ?: "",
            mealType = map["mealType"] as? String ?: "",
            createdAt = map["createdAt"] as? String ?: ""
        )
    }
}
