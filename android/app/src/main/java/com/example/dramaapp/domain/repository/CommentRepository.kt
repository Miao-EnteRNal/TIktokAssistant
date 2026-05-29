package com.example.dramaapp.domain.repository

import com.example.dramaapp.domain.model.Comment

interface CommentRepository {
    suspend fun getComments(videoId: Long): Result<List<Comment>>

    suspend fun createComment(
        videoId: Long,
        userId: Long?,
        userName: String,
        avatarUrl: String?,
        content: String,
        parentId: Long? = null,
        replyToUserName: String? = null
    ): Result<Comment>

    suspend fun getCommentReplies(commentId: Long): Result<List<Comment>>

    suspend fun getCommentCount(videoId: Long): Result<Int>
}