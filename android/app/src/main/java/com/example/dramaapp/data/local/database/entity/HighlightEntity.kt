package com.example.dramaapp.data.local.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "highlights",
    foreignKeys = [
        ForeignKey(
            entity = VideoEntity::class,
            parentColumns = ["id"],
            childColumns = ["videoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["videoId"])]
)
data class HighlightEntity(
    @PrimaryKey val id: Long,
    val videoId: Long,
    val timestamp: Long,
    val duration: Long,
    val type: String,
    val title: String,
    val description: String,
    val interactionType: String,
    val config: String,
    val lastUpdated: Long = System.currentTimeMillis()
)
