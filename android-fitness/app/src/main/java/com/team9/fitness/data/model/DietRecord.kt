package com.team9.fitness.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class DietRecord(
    val id: Long = 0,
    val userId: Long = 0,
    val foodId: Long = 0,
    val foodName: String = "",
    val amount: Double = 0.0,
    val totalCalories: Double = 0.0,
    val totalCarbohydrates: Double = 0.0,
    val totalProtein: Double = 0.0,
    val totalFat: Double = 0.0,
    val mealTime: String = "",
    val mealType: String = "",
    val createdAt: String = ""
) : Parcelable
