package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthRequest(
    @SerialName("username")
    val username: String,

    @SerialName("password")
    val password: String,

    @SerialName("securityAnswer")
    val securityAnswer: String? = null,

    // For password recovery - the new password to set
    @SerialName("newPassword")
    val newPassword: String? = null
)
