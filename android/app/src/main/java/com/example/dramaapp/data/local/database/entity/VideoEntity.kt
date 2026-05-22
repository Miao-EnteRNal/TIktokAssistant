package com.example.dramaapp.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val id: Long,
    val seriesId: Long,
    val episode: Int,
    val title: String,
    val videoUrl: String,
    val duration: Long,
    val status: String,
    val createdAt: String,
    val lastUpdated: Long = System.currentTimeMillis()
)
