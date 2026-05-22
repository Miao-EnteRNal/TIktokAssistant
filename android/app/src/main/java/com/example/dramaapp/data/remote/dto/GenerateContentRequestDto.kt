package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class GenerateContentRequestDto(
    val prompt: String,
    val context: String,
    val branchId: Long
)
