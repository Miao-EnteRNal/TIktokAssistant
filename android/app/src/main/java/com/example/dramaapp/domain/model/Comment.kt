package com.example.dramaapp.domain.model

data class Comment(
    val id: Long,
    val videoId: Long,
    val userId: Long? = null,
    val userName: String,
    val avatarUrl: String? = null,
    val content: String,
    val parentId: Long? = null,
    val replyToUserName: String? = null,
    val createdAt: String,
    val replies: List<Comment> = emptyList()
)