package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.CommentDto
import com.example.dramaapp.data.remote.dto.CreateCommentRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CommentApi {
    @GET("api/comments/{videoId}")
    suspend fun getComments(
        @Path("videoId") videoId: Long,
        @Query("sort") sort: String? = null
    ): List<CommentDto>

    @POST("api/comments")
    suspend fun createComment(@Body request: CreateCommentRequestDto): CommentDto

    @POST("api/comments/{id}/like")
    suspend fun likeComment(@Path("id") commentId: Long): CommentDto

    @POST("api/comments/{id}/unlike")
    suspend fun unlikeComment(@Path("id") commentId: Long): CommentDto
}