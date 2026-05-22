package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HighlightDto(
    @SerialName("id")
    val id: Long,

    @SerialName("videoId")
    val videoId: Long,

    @SerialName("timestamp")
    val timestamp: Long,

    @SerialName("duration")
    val duration: Long,

    @SerialName("type")
    val type: String,

    @SerialName("title")
    val title: String,

    @SerialName("description")
    val description: String,

    @SerialName("interactionType")
    val interactionType: String,

    @SerialName("config")
    val config: String
)
