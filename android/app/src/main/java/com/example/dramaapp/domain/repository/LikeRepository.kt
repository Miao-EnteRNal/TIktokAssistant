package com.example.dramaapp.domain.repository

interface LikeRepository {
    suspend fun toggleLike(videoId: Long, userId: Long): Result<LikeResult>
    suspend fun getLikeStatus(videoId: Long, userId: Long): Result<LikeResult>
    suspend fun getLikeCount(videoId: Long): Result<Long>
}

data class LikeResult(
    val liked: Boolean,
    val likeCount: Long
)