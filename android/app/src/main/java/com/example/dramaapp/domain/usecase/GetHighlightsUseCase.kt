package com.example.dramaapp.domain.usecase

import com.example.dramaapp.domain.model.Highlight
import com.example.dramaapp.domain.repository.HighlightRepository
import javax.inject.Inject

class GetHighlightsUseCase @Inject constructor(
    private val repository: HighlightRepository
) {
    suspend operator fun invoke(videoId: Long): Result<List<Highlight>> {
        return repository.getHighlights(videoId)
    }
}