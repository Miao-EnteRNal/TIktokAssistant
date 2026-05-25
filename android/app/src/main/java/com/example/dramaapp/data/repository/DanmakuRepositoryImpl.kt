package com.example.dramaapp.data.repository

import com.example.dramaapp.data.remote.api.DanmakuApi
import com.example.dramaapp.data.remote.dto.CreateDanmakuRequestDto
import com.example.dramaapp.data.remote.sse.DanmakuSseClient
import com.example.dramaapp.domain.model.Danmaku
import com.example.dramaapp.domain.model.DanmakuSize
import com.example.dramaapp.domain.repository.DanmakuRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DanmakuRepositoryImpl @Inject constructor(
    private val danmakuApi: DanmakuApi,
    private val danmakuSseClient: DanmakuSseClient
) : DanmakuRepository {

    override suspend fun getDanmaku(videoId: Long): Result<List<Danmaku>> {
        return try {
            val dtos = danmakuApi.getDanmaku(videoId)
            val danmakuList = dtos.map { it.toDanmaku() }
            Result.success(danmakuList)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createDanmaku(
        videoId: Long,
        userId: Long,
        content: String,
        color: String,
        fontSize: DanmakuSize,
        timestamp: Long,
        positionY: Float
    ): Result<Danmaku> {
        return try {
            val request = CreateDanmakuRequestDto(
                videoId = videoId,
                userId = userId,
                content = content,
                color = color,
                fontSize = fontSize.name,
                timestamp = timestamp,
                positionY = positionY
            )
            val dto = danmakuApi.createDanmaku(request)
            Result.success(dto.toDanmaku())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeDanmaku(videoId: Long): Flow<Danmaku> {
        return danmakuSseClient.connect(videoId)
    }

    private fun com.example.dramaapp.data.remote.dto.DanmakuDto.toDanmaku(): Danmaku {
        return Danmaku(
            id = id,
            videoId = videoId,
            userId = userId,
            content = content,
            color = color,
            fontSize = try {
                DanmakuSize.valueOf(fontSize.uppercase())
            } catch (e: Exception) {
                DanmakuSize.MEDIUM
            },
            timestamp = timestamp.toLong(),
            positionX = positionX,
            positionY = positionY,
            createdAt = createdAt
        )
    }
}