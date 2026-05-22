package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BranchOptionDto(
    @SerialName("id")
    val id: Long,

    @SerialName("optionText")
    val optionText: String,

    @SerialName("contentUrl")
    val contentUrl: String,

    @SerialName("sortOrder")
    val sortOrder: Int
)
