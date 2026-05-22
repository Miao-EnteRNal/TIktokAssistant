package com.example.dramaapp.data.repository

import com.example.dramaapp.data.remote.api.HighlightApi
import com.example.dramaapp.domain.model.Highlight
import com.example.dramaapp.domain.model.toHighlightList
import com.example.dramaapp.domain.repository.HighlightRepository
import javax.inject.Inject

class HighlightRepositoryImpl @Inject constructor(
    private val highlightApi: HighlightApi
) : HighlightRepository {

    override suspend fun getHighlights(videoId: Long): Result<List<Highlight>> {
        return try {
            val highlights = highlightApi.getHighlightsByVideoId(videoId).toHighlightList()
            Result.success(highlights)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
