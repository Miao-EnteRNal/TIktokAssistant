package com.example.dramaapp.domain.model

data class Comment(
    val id: Long,
    val videoId: Long,
    val userId: Long,
    val username: String,
    val avatarUrl: String?,
    val content: String,
    val likeCount: Long,
    val isLiked: Boolean,
    val createdAt: String,
    val replies: List<CommentReply> = emptyList()
)

data class CommentReply(
    val id: Long,
    val commentId: Long,
    val userId: Long,
    val username: String,
    val avatarUrl: String?,
    val content: String,
    val likeCount: Long,
    val isLiked: Boolean,
    val createdAt: String
)