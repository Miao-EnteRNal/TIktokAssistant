package com.example.dramaapp.data.repository

import android.util.Log
import com.example.dramaapp.data.remote.api.CommentApi
import com.example.dramaapp.data.remote.dto.CreateCommentRequestDto
import com.example.dramaapp.domain.model.Comment
import com.example.dramaapp.domain.repository.CommentRepository
import javax.inject.Inject

private const val TAG = "CommentRepositoryImpl"

class CommentRepositoryImpl @Inject constructor(
    private val commentApi: CommentApi
) : CommentRepository {

    override suspend fun getComments(videoId: Long): Result<List<Comment>> {
        return try {
            Log.d(TAG, "getComments: videoId=$videoId")
            val dtos = commentApi.getComments(videoId)
            Log.d(TAG, "getComments response: ${dtos.size} comments")
            val comments = dtos.map { dto ->
                Comment(
                    id = dto.id,
                    videoId = dto.videoId,
                    userId = dto.userId,
                    userName = dto.userName,
                    avatarUrl = dto.avatarUrl,
                    content = dto.content,
                    parentId = dto.parentId,
                    replyToUserName = dto.replyToUserName,
                    createdAt = dto.createdAt
                )
            }
            Result.success(comments)
        } catch (e: Exception) {
            Log.e(TAG, "getComments error: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun createComment(
        videoId: Long,
        userId: Long?,
        userName: String,
        avatarUrl: String?,
        content: String,
        parentId: Long?,
        replyToUserName: String?
    ): Result<Comment> {
        return try {
            Log.d(TAG, "createComment: videoId=$videoId, userId=$userId, userName=$userName, content=$content")
            val request = CreateCommentRequestDto(
                userId = userId,
                userName = userName,
                avatarUrl = avatarUrl,
                content = content,
                parentId = parentId,
                replyToUserName = replyToUserName
            )
            val response = commentApi.createComment(videoId, request)
            Log.d(TAG, "createComment response: success=${response.success}")

            if (response.success && response.comment != null) {
                val comment = Comment(
                    id = response.comment.id,
                    videoId = response.comment.videoId,
                    userId = response.comment.userId,
                    userName = response.comment.userName,
                    avatarUrl = response.comment.avatarUrl,
                    content = response.comment.content,
                    parentId = response.comment.parentId,
                    replyToUserName = response.comment.replyToUserName,
                    createdAt = response.comment.createdAt
                )
                Log.d(TAG, "createComment success: commentId=${comment.id}")
                Result.success(comment)
            } else {
                val errorMsg = response.message.ifEmpty { "Failed to create comment" }
                Log.e(TAG, "createComment error: $errorMsg")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "createComment error: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun getCommentReplies(commentId: Long): Result<List<Comment>> {
        return try {
            val dtos = commentApi.getCommentReplies(commentId)
            val replies = dtos.map { dto ->
                Comment(
                    id = dto.id,
                    videoId = dto.videoId,
                    userId = dto.userId,
                    userName = dto.userName,
                    avatarUrl = dto.avatarUrl,
                    content = dto.content,
                    parentId = dto.parentId,
                    replyToUserName = dto.replyToUserName,
                    createdAt = dto.createdAt
                )
            }
            Result.success(replies)
        } catch (e: Exception) {
            Log.e(TAG, "getCommentReplies error: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun getCommentCount(videoId: Long): Result<Int> {
        return try {
            val response = commentApi.getCommentCount(videoId)
            Result.success(response.count)
        } catch (e: Exception) {
            Log.e(TAG, "getCommentCount error: ${e.message}", e)
            Result.failure(e)
        }
    }
}