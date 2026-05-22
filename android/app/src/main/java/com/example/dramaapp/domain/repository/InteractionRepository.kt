package com.example.dramaapp.domain.repository

import com.example.dramaapp.domain.model.Interaction

interface InteractionRepository {
    suspend fun createInteraction(
        highlightId: Long,
        userId: Long,
        type: String,
        content: String?
    ): Result<Interaction>

    suspend fun getInteractionCount(highlightId: Long): Result<Long>
}
