package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthResponse(
    @SerialName("success")
    val success: Boolean,

    @SerialName("message")
    val message: String? = null,

    @SerialName("userId")
    val userId: Long? = null,

    @SerialName("username")
    val username: String? = null,

    @SerialName("avatar")
    val avatar: String? = null,

    @SerialName("securityQuestion")
    val securityQuestion: String? = null
)
