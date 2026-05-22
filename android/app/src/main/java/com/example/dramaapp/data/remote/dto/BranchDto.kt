package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BranchDto(
    @SerialName("id")
    val id: Long,

    @SerialName("videoId")
    val videoId: Long,

    @SerialName("timestamp")
    val timestamp: Long,

    @SerialName("title")
    val title: String,

    @SerialName("type")
    val type: String,

    @SerialName("options")
    val options: List<BranchOptionDto>
)
