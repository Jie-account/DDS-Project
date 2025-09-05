package com.team9.fitness.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ExerciseRecord(
    val id: Long = 0,
    val userId: Long = 0,
    val exerciseId: Long = 0,
    val exerciseName: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val durationSeconds: Long = 0,
    val avgHeartRate: Double = 0.0,
    val maxHeartRate: Double = 0.0,
    val avgSpeed: Double = 0.0,
    val maxSpeed: Double = 0.0,
    val status: String = "进行中",
    val hasSpeed: Boolean = false,
    val hasHeartRate: Boolean = false,
    val createdAt: String = "",
    val updatedAt: String = ""
) : Parcelable
