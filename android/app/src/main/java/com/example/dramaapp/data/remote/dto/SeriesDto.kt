package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SeriesDto(
    @SerialName("id")
    val id: Long,

    @SerialName("title")
    val title: String,

    @SerialName("coverUrl")
    val coverUrl: String?,

    @SerialName("description")
    val description: String?,

    @SerialName("totalEpisodes")
    val totalEpisodes: Int?,

    @SerialName("status")
    val status: String?,

    @SerialName("createdAt")
    val createdAt: String,

    @SerialName("updatedAt")
    val updatedAt: String?
)
