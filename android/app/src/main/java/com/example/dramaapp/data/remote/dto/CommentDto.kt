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
    val userId: Long? = null,

    @SerialName("userName")
    val userName: String,

    @SerialName("avatarUrl")
    val avatarUrl: String? = null,

    @SerialName("content")
    val content: String,

    @SerialName("parentId")
    val parentId: Long? = null,

    @SerialName("replyToUserName")
    val replyToUserName: String? = null,

    @SerialName("createdAt")
    val createdAt: String = ""
)

@Serializable
data class CreateCommentRequestDto(
    @SerialName("userId")
    val userId: Long? = null,

    @SerialName("userName")
    val userName: String,

    @SerialName("avatarUrl")
    val avatarUrl: String? = null,

    @SerialName("content")
    val content: String,

    @SerialName("parentId")
    val parentId: Long? = null,

    @SerialName("replyToUserName")
    val replyToUserName: String? = null
)

@Serializable
data class CommentResponseDto(
    @SerialName("success")
    val success: Boolean = false,

    @SerialName("message")
    val message: String = "",

    @SerialName("comment")
    val comment: CommentDto? = null
)

@Serializable
data class CommentCountResponseDto(
    @SerialName("count")
    val count: Int = 0
)