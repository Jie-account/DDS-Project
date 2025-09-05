package com.team9.fitness.data.repository

import com.team9.fitness.data.api.ApiService
import com.team9.fitness.data.model.ExerciseRecord
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExerciseRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getExerciseRecords(userId: Long): Result<List<ExerciseRecord>> {
        return try {
            val response = apiService.getExerciseRecords(userId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val records = if (data is Map<*, *> && data.containsKey("records")) {
                    // 处理嵌套数据结构: data.data.records
                    @Suppress("UNCHECKED_CAST")
                    (data["records"] as? List<Map<String, Any>>)?.map { recordMap ->
                        mapToExerciseRecord(recordMap)
                    } ?: emptyList()
                } else {
                    emptyList()
                }
                Result.success(records)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取运动记录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getExerciseRecordsByStatus(userId: Long, status: String): Result<List<ExerciseRecord>> {
        return try {
            val response = apiService.getExerciseRecordsByStatus(userId, status)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val records = if (data is Map<*, *> && data.containsKey("records")) {
                    // 处理嵌套数据结构: data.data.records
                    @Suppress("UNCHECKED_CAST")
                    (data["records"] as? List<Map<String, Any>>)?.map { recordMap ->
                        mapToExerciseRecord(recordMap)
                    } ?: emptyList()
                } else {
                    emptyList()
                }
                Result.success(records)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取运动记录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getExerciseRecordById(id: Long): Result<ExerciseRecord> {
        return try {
            val response = apiService.getExerciseRecordById(id)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val record = if (data is Map<*, *>) {
                    mapToExerciseRecord(data)
                } else {
                    ExerciseRecord()
                }
                Result.success(record)
            } else {
                Result.failure(Exception(response.body()?.message ?: "获取运动记录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun startExercise(record: ExerciseRecord): Result<ExerciseRecord> {
        return try {
            val response = apiService.startExercise(record)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val resultRecord = if (data is Map<*, *>) {
                    mapToExerciseRecord(data)
                } else {
                    ExerciseRecord()
                }
                Result.success(resultRecord)
            } else {
                Result.failure(Exception(response.body()?.message ?: "开始运动失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun endExercise(recordId: Long, endData: Map<String, Any>): Result<ExerciseRecord> {
        return try {
            val response = apiService.endExercise(recordId, endData)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                val resultRecord = if (data is Map<*, *>) {
                    mapToExerciseRecord(data)
                } else {
                    ExerciseRecord()
                }
                Result.success(resultRecord)
            } else {
                Result.failure(Exception(response.body()?.message ?: "结束运动失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteExerciseRecord(id: Long): Result<Unit> {
        return try {
            val response = apiService.deleteExerciseRecord(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "删除运动记录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun mapToExerciseRecord(map: Map<String, Any>): ExerciseRecord {
        return ExerciseRecord(
            id = (map["id"] as? Number)?.toLong() ?: 0L,
            userId = (map["userId"] as? Number)?.toLong() ?: 0L,
            exerciseId = (map["exerciseId"] as? Number)?.toLong() ?: 0L,
            exerciseName = map["exerciseName"] as? String ?: "",
            startTime = map["startTime"] as? String ?: "",
            endTime = map["endTime"] as? String ?: "",
            durationSeconds = (map["durationSeconds"] as? Number)?.toLong() ?: 0L,
            avgHeartRate = (map["avgHeartRate"] as? Number)?.toDouble() ?: 0.0,
            maxHeartRate = (map["maxHeartRate"] as? Number)?.toDouble() ?: 0.0,
            avgSpeed = (map["avgSpeed"] as? Number)?.toDouble() ?: 0.0,
            maxSpeed = (map["maxSpeed"] as? Number)?.toDouble() ?: 0.0,
            status = map["status"] as? String ?: "进行中",
            hasSpeed = map["hasSpeed"] as? Boolean ?: false,
            hasHeartRate = map["hasHeartRate"] as? Boolean ?: false,
            createdAt = map["createdAt"] as? String ?: "",
            updatedAt = map["updatedAt"] as? String ?: ""
        )
    }
}
