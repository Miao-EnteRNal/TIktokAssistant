package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.InteractionDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface InteractionApi {
    @POST("api/interactions")
    suspend fun createInteraction(@Body interaction: InteractionDto): InteractionDto

    @GET("api/interactions/count/{highlightId}")
    suspend fun getInteractionCount(@Path("highlightId") highlightId: Long): Long
}