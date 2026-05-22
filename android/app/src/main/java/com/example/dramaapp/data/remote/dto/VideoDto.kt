package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VideoDto(
    @SerialName("id")
    val id: Long,

    @SerialName("seriesId")
    val seriesId: Long,

    @SerialName("episode")
    val episode: Int,

    @SerialName("title")
    val title: String,

    @SerialName("videoUrl")
    val videoUrl: String,

    @SerialName("duration")
    val duration: Long,

    @SerialName("status")
    val status: String,

    @SerialName("createdAt")
    val createdAt: String
)
