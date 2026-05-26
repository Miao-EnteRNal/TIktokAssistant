package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponse(
    @SerialName("success")
    val success: Boolean,

    @SerialName("message")
    val message: String? = null,

    @SerialName("id")
    val id: Long? = null,

    @SerialName("username")
    val username: String? = null,

    @SerialName("avatar")
    val avatar: String? = null,

    @SerialName("avatarUrl")
    val avatarUrl: String? = null,

    @SerialName("createdAt")
    val createdAt: String? = null,

    @SerialName("updatedAt")
    val updatedAt: String? = null
)
