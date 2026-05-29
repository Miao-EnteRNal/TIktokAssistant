package com.example.dramaapp.data.repository

import com.example.dramaapp.data.remote.api.LikeApi
import com.example.dramaapp.data.remote.api.LikeResponse
import com.example.dramaapp.domain.repository.LikeRepository
import com.example.dramaapp.domain.repository.LikeResult
import javax.inject.Inject

class LikeRepositoryImpl @Inject constructor(
    private val likeApi: LikeApi
) : LikeRepository {

    override suspend fun toggleLike(videoId: Long, userId: Long): Result<LikeResult> {
        return try {
            val response = likeApi.toggleLike(videoId, userId)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Result.success(LikeResult(body.liked, body.likeCount))
            } else {
                Result.failure(Exception("Failed to toggle like"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getLikeStatus(videoId: Long, userId: Long): Result<LikeResult> {
        return try {
            val response = likeApi.getLikeStatus(videoId, userId)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Result.success(LikeResult(body.liked, body.likeCount))
            } else {
                Result.failure(Exception("Failed to get like status"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getLikeCount(videoId: Long): Result<Long> {
        return try {
            val response = likeApi.getLikeCount(videoId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.likeCount)
            } else {
                Result.failure(Exception("Failed to get like count"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}