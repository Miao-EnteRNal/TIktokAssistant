package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.HighlightDto
import retrofit2.http.GET
import retrofit2.http.Path

interface HighlightApi {
    @GET("api/highlights/video/{videoId}")
    suspend fun getHighlightsByVideoId(@Path("videoId") videoId: Long): List<HighlightDto>

    @GET("api/highlights/{id}")
    suspend fun getHighlightById(@Path("id") id: Long): HighlightDto
}