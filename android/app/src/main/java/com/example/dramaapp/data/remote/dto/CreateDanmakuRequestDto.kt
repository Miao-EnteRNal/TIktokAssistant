package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateDanmakuRequestDto(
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
    val timestamp: Long,

    @SerialName("positionY")
    val positionY: Float
)