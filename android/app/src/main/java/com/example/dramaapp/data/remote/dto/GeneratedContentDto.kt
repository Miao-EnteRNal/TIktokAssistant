package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class GeneratedContentDto(
    val content: String,
    val type: String
)
