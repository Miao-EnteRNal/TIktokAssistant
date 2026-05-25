package com.example.dramaapp.domain.repository

import com.example.dramaapp.domain.model.Danmaku
import com.example.dramaapp.domain.model.DanmakuSize
import kotlinx.coroutines.flow.Flow

interface DanmakuRepository {
    suspend fun getDanmaku(videoId: Long): Result<List<Danmaku>>

    suspend fun createDanmaku(
        videoId: Long,
        userId: Long,
        content: String,
        color: String,
        fontSize: DanmakuSize,
        timestamp: Long,
        positionY: Float
    ): Result<Danmaku>

    fun observeDanmaku(videoId: Long): Flow<Danmaku>
}