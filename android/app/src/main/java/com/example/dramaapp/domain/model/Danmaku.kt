package com.example.dramaapp.domain.model

data class Danmaku(
    val id: Long,
    val videoId: Long,
    val userId: Long,
    val content: String,
    val color: String,
    val fontSize: DanmakuSize,
    val timestamp: Long,
    val positionX: Float,
    val positionY: Float,
    val createdAt: String
)

enum class DanmakuSize {
    SMALL,
    MEDIUM,
    LARGE
}

fun DanmakuSize.toFontSizeSp(): Float {
    return when (this) {
        DanmakuSize.SMALL -> 14f
        DanmakuSize.MEDIUM -> 18f
        DanmakuSize.LARGE -> 24f
    }
}