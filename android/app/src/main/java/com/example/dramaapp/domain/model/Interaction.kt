package com.example.dramaapp.domain.model

data class Interaction(
    val id: Long,
    val highlightId: Long,
    val userId: String,
    val interactionType: String,
    val content: String,
    val createdAt: String
)
