package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.CommentDto
import com.example.dramaapp.data.remote.dto.CreateCommentRequestDto
import com.example.dramaapp.data.remote.dto.CommentResponseDto
import com.example.dramaapp.data.remote.dto.CommentCountResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CommentApi {
    @GET("api/comments/video/{videoId}")
    suspend fun getComments(@Path("videoId") videoId: Long): List<CommentDto>

    @POST("api/comments/video/{videoId}")
    suspend fun createComment(
        @Path("videoId") videoId: Long,
        @Body request: CreateCommentRequestDto
    ): CommentResponseDto

    @GET("api/comments/{commentId}/replies")
    suspend fun getCommentReplies(@Path("commentId") commentId: Long): List<CommentDto>

    @GET("api/comments/video/{videoId}/count")
    suspend fun getCommentCount(@Path("videoId") videoId: Long): CommentCountResponseDto
}