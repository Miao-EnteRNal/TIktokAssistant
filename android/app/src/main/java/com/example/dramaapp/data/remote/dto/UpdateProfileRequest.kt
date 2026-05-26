package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateUsernameRequest(
    @SerialName("username")
    val username: String
)

@Serializable
data class UpdatePasswordRequest(
    @SerialName("currentPassword")
    val currentPassword: String,

    @SerialName("newPassword")
    val newPassword: String
)