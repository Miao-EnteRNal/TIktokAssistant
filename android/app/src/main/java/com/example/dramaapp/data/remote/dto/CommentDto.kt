package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CommentDto(
    @SerialName("id")
    val id: Long,

    @SerialName("videoId")
    val videoId: Long,

    @SerialName("userId")
    val userId: Long,

    @SerialName("userName")
    val userName: String,

    @SerialName("userAvatar")
    val userAvatar: String? = null,

    @SerialName("content")
    val content: String,

    @SerialName("parentId")
    val parentId: Long? = null,

    @SerialName("replyToUserId")
    val replyToUserId: Long? = null,

    @SerialName("replyToUserName")
    val replyToUserName: String? = null,

    @SerialName("likes")
    val likes: Int = 0,

    @SerialName("isPinned")
    val isPinned: Boolean = false,

    @SerialName("createdAt")
    val createdAt: String = "",

    @SerialName("replies")
    val replies: List<CommentDto> = emptyList()
)

@Serializable
data class CreateCommentRequestDto(
    @SerialName("videoId")
    val videoId: Long,

    @SerialName("userId")
    val userId: Long,

    @SerialName("content")
    val content: String,

    @SerialName("parentId")
    val parentId: Long? = null
)