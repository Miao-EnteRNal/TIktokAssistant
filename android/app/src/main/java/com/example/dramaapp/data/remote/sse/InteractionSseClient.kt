package com.example.dramaapp.data.remote.sse

import com.example.dramaapp.domain.model.InteractionStats
import com.example.dramaapp.util.Constants
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.retryWhen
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
class InteractionSseClient @Inject constructor(
    private val client: OkHttpClient
) {
    fun connect(videoId: Long): Flow<InteractionStats> = callbackFlow {
        val request = Request.Builder()
            .url("${Constants.BASE_URL}/api/interactions/stream/$videoId")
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
                    val dto = json.decodeFromString<InteractionStatsDto>(data)
                    val stats = InteractionStats(
                        highlightId = dto.highlightId,
                        interactionType = dto.interactionType,
                        count = dto.count
                    )
                    trySend(stats)
                } catch (e: Exception) {
                    close(e)
                }
            }

            override fun onClosed(eventSource: EventSource) {
                close()
            }

            override fun onFailure(eventSource: EventSource, t: Throwable?, response: okhttp3.Response?) {
                close(t ?: IOException("SSE connection failed"))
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

@kotlinx.serialization.Serializable
private data class InteractionStatsDto(
    val highlightId: Long,
    val interactionType: String,
    val count: Long
)
