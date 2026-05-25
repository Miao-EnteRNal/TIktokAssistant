package com.example.dramaapp.domain.repository

import com.example.dramaapp.domain.model.Comment
import com.example.dramaapp.domain.model.CommentReply

interface CommentRepository {
    suspend fun getComments(
        videoId: Long,
        sort: String? = null
    ): Result<List<Comment>>

    suspend fun createComment(
        videoId: Long,
        userId: Long,
        content: String,
        parentId: Long? = null
    ): Result<Comment>

    suspend fun likeComment(commentId: Long): Result<Comment>

    suspend fun unlikeComment(commentId: Long): Result<Comment>
}