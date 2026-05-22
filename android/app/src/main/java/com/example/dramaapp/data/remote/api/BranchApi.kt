package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.BranchDto
import com.example.dramaapp.data.remote.dto.GenerateContentRequestDto
import com.example.dramaapp.data.remote.dto.GeneratedContentDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface BranchApi {
    @GET("api/branches/video/{videoId}")
    suspend fun getBranchesByVideoId(@Path("videoId") videoId: Long): List<BranchDto>

    @GET("api/branches/{id}")
    suspend fun getBranchById(@Path("id") id: Long): BranchDto

    @POST("api/branches/generate")
    suspend fun generateContent(@Body request: GenerateContentRequestDto): GeneratedContentDto
}