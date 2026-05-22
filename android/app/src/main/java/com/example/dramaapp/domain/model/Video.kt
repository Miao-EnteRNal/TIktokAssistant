package com.example.dramaapp.domain.model

data class Video(
    val id: Long,
    val seriesId: Long,
    val episode: Int,
    val title: String,
    val videoUrl: String,
    val duration: Long,
    val status: String,
    val createdAt: String
)
