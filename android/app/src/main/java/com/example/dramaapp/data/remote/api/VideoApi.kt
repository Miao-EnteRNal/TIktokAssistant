package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.VideoDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface VideoApi {
    @GET("api/videos")
    suspend fun getAllVideos(): List<VideoDto>

    @GET("api/videos/{id}")
    suspend fun getVideoById(@Path("id") id: Long): VideoDto

    @GET("api/videos/series/{seriesId}")
    suspend fun getVideosBySeriesId(@Path("seriesId") seriesId: Long): List<VideoDto>

    @GET("api/videos/search")
    suspend fun searchVideos(@Query("keyword") keyword: String): List<VideoDto>
}