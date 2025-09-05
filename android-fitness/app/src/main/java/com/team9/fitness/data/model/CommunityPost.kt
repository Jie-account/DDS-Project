package com.team9.fitness.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CommunityPost(
    val id: Long = 0,
    val userId: Long = 0,
    val title: String = "",
    val content: String = "",
    val likeCount: Int = 0,
    val commentCount: Int = 0,
    val favoriteCount: Int = 0,
    val isLiked: Boolean = false,
    val isFavorited: Boolean = false,
    val createdAt: String = "",
    val updatedAt: String = ""
) : Parcelable
