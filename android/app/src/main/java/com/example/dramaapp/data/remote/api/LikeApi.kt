package com.example.dramaapp.data.remote.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface LikeApi {

    @POST("api/likes/toggle")
    suspend fun toggleLike(
        @Query("videoId") videoId: Long,
        @Query("userId") userId: Long
    ): Response<LikeResponse>

    @GET("api/likes/status")
    suspend fun getLikeStatus(
        @Query("videoId") videoId: Long,
        @Query("userId") userId: Long
    ): Response<LikeResponse>

    @GET("api/likes/count/{videoId}")
    suspend fun getLikeCount(@Path("videoId") videoId: Long): Response<LikeResponse>
}

@kotlinx.serialization.Serializable
data class LikeResponse(
    val success: Boolean = false,
    val liked: Boolean = false,
    val likeCount: Long = 0,
    val message: String? = null
)