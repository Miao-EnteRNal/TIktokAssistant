package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.CreateDanmakuRequestDto
import com.example.dramaapp.data.remote.dto.DanmakuDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface DanmakuApi {
    @GET("api/danmaku/{videoId}")
    suspend fun getDanmaku(@Path("videoId") videoId: Long): List<DanmakuDto>

    @POST("api/danmaku")
    suspend fun createDanmaku(@Body request: CreateDanmakuRequestDto): DanmakuDto
}