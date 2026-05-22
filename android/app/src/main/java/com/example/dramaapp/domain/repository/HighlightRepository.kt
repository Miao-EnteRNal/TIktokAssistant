package com.example.dramaapp.domain.repository

import com.example.dramaapp.domain.model.Highlight

interface HighlightRepository {
    suspend fun getHighlights(videoId: Long): Result<List<Highlight>>
}
