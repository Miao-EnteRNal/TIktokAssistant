package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InteractionDto(
    @SerialName("id")
    val id: Long,

    @SerialName("highlightId")
    val highlightId: Long,

    @SerialName("userId")
    val userId: String,

    @SerialName("interactionType")
    val interactionType: String,

    @SerialName("content")
    val content: String,

    @SerialName("createdAt")
    val createdAt: String
)
