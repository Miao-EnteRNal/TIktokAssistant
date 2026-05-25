package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    @SerialName("id")
    val id: Long,

    @SerialName("username")
    val username: String,

    @SerialName("avatar")
    val avatar: String? = null
)
