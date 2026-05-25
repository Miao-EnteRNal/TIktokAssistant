package com.example.dramaapp.data.remote.sse

import com.example.dramaapp.domain.model.Danmaku
import com.example.dramaapp.domain.model.DanmakuSize
import com.example.dramaapp.util.Constants
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.retryWhen
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DanmakuSseClient @Inject constructor(
    private val client: OkHttpClient
) {
    fun connect(videoId: Long): Flow<Danmaku> = callbackFlow {
        val request = Request.Builder()
            .url("${Constants.BASE_URL}/api/danmaku/stream/$videoId")
            .build()

        val eventSourceFactory = EventSources.createFactory(client)

        val eventSourceListener = object : EventSourceListener() {
            override fun onEvent(
                eventSource: EventSource,
                id: String?,
                type: String?,
                data: String
            ) {
                try {
                    val json = Json { ignoreUnknownKeys = true }
                    val dto = json.decodeFromString<DanmakuEventDto>(data)
                    val danmaku = Danmaku(
                        id = dto.id,
                        videoId = dto.videoId,
                        userId = dto.userId,
                        content = dto.content,
                        color = dto.color,
                        fontSize = try {
                            DanmakuSize.valueOf(dto.fontSize)
                        } catch (e: Exception) {
                            DanmakuSize.MEDIUM
                        },
                        timestamp = dto.timestamp,
                        positionX = dto.positionX,
                        positionY = dto.positionY,
                        createdAt = dto.createdAt
                    )
                    trySend(danmaku)
                } catch (e: Exception) {
                    close(e)
                }
            }

            override fun onClosed(eventSource: EventSource) {
                close()
            }

            override fun onFailure(eventSource: EventSource, t: Throwable?, response: okhttp3.Response?) {
                close(t ?: IOException("Danmaku SSE connection failed"))
            }
        }

        val eventSource = eventSourceFactory.newEventSource(request, eventSourceListener)

        awaitClose {
            eventSource.cancel()
        }
    }.retryWhen { cause, attempt ->
        attempt < 3 && cause is IOException
    }
}

@Serializable
private data class DanmakuEventDto(
    val id: Long,
    val videoId: Long,
    val userId: Long,
    val content: String,
    val color: String,
    val fontSize: String,
    val timestamp: Long,
    val positionX: Float,
    val positionY: Float,
    val createdAt: String
)