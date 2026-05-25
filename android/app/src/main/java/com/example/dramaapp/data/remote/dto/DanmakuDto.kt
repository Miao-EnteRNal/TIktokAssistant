package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DanmakuDto(
    @SerialName("id")
    val id: Long,

    @SerialName("videoId")
    val videoId: Long,

    @SerialName("userId")
    val userId: Long,

    @SerialName("content")
    val content: String,

    @SerialName("color")
    val color: String,

    @SerialName("fontSize")
    val fontSize: String,

    @SerialName("timestamp")
    val timestamp: Double,

    // Optional fields with defaults for backward compatibility
    @SerialName("positionX")
    val positionX: Float = 0f,

    @SerialName("positionY")
    val positionY: Float = 0f,

    @SerialName("createdAt")
    val createdAt: String = ""
)
