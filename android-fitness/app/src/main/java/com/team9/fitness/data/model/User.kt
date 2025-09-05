package com.team9.fitness.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    val id: Long = 0,
    val username: String = "",
    val createTime: String = "",
    val updateTime: String = ""
) : Parcelable
