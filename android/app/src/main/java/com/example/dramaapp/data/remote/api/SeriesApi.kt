package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.SeriesDto
import com.example.dramaapp.data.remote.dto.VideoDto
import retrofit2.http.GET
import retrofit2.http.Path

interface SeriesApi {
    @GET("api/series")
    suspend fun getAllSeries(): List<SeriesDto>

    @GET("api/series/{id}")
    suspend fun getSeriesById(@Path("id") id: Long): SeriesDto

    @GET("api/series/{id}/videos")
    suspend fun getSeriesVideos(@Path("id") id: Long): List<VideoDto>
}
