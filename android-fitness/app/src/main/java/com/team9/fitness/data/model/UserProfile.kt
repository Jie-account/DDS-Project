package com.team9.fitness.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserProfile(
    val id: Long = 0,
    val userId: Long = 0,
    val name: String = "",
    val height: Double = 0.0,
    val weight: Double = 0.0,
    val gender: String = "",
    val birthday: String = "",
    val des: String = "",
    val location: String = "",
    val createdAt: String = "",
    val updatedAt: String = ""
) : Parcelable
