package com.example.dramaapp.data.repository

import com.example.dramaapp.data.remote.api.CommentApi
import com.example.dramaapp.data.remote.dto.CreateCommentRequestDto
import com.example.dramaapp.domain.model.Comment
import com.example.dramaapp.domain.model.CommentReply
import com.example.dramaapp.domain.repository.CommentRepository
import javax.inject.Inject

class CommentRepositoryImpl @Inject constructor(
    private val commentApi: CommentApi
) : CommentRepository {

    override suspend fun getComments(
        videoId: Long,
        sort: String?
    ): Result<List<Comment>> {
        return try {
            val dtos = commentApi.getComments(videoId, sort)
            val comments = dtos.map { it.toComment() }
            Result.success(comments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createComment(
        videoId: Long,
        userId: Long,
        content: String,
        parentId: Long?
    ): Result<Comment> {
        return try {
            val request = CreateCommentRequestDto(
                videoId = videoId,
                userId = userId,
                content = content,
                parentId = parentId
            )
            val dto = commentApi.createComment(request)
            Result.success(dto.toComment())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun likeComment(commentId: Long): Result<Comment> {
        return try {
            val dto = commentApi.likeComment(commentId)
            Result.success(dto.toComment())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun unlikeComment(commentId: Long): Result<Comment> {
        return try {
            val dto = commentApi.unlikeComment(commentId)
            Result.success(dto.toComment())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun com.example.dramaapp.data.remote.dto.CommentDto.toComment(): Comment {
        return Comment(
            id = id,
            videoId = videoId,
            userId = userId,
            username = userName,
            avatarUrl = userAvatar,
            content = content,
            likeCount = likes.toLong(),
            isLiked = false, // Backend doesn't track per-user like status
            createdAt = createdAt.toString(),
            replies = replies.map { it.toCommentReply() }
        )
    }

    private fun com.example.dramaapp.data.remote.dto.CommentDto.toCommentReply(): CommentReply {
        return CommentReply(
            id = id,
            commentId = parentId ?: 0L,
            userId = userId,
            username = userName,
            avatarUrl = userAvatar,
            content = content,
            likeCount = likes.toLong(),
            isLiked = false,
            createdAt = createdAt.toString()
        )
    }
}