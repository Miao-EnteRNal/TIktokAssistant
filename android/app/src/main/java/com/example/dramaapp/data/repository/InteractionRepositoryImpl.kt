package com.example.dramaapp.data.repository

import com.example.dramaapp.data.remote.api.InteractionApi
import com.example.dramaapp.data.remote.dto.InteractionDto
import com.example.dramaapp.domain.model.Interaction
import com.example.dramaapp.domain.model.toInteraction
import com.example.dramaapp.domain.repository.InteractionRepository
import javax.inject.Inject

class InteractionRepositoryImpl @Inject constructor(
    private val interactionApi: InteractionApi
) : InteractionRepository {

    override suspend fun createInteraction(
        highlightId: Long,
        userId: Long,
        type: String,
        content: String?
    ): Result<Interaction> {
        return try {
            val dto = InteractionDto(
                id = 0,
                highlightId = highlightId,
                userId = userId.toString(),
                interactionType = type,
                content = content ?: "",
                createdAt = ""
            )
            val interaction = interactionApi.createInteraction(dto).toInteraction()
            Result.success(interaction)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getInteractionCount(highlightId: Long): Result<Long> {
        return try {
            val count = interactionApi.getInteractionCount(highlightId)
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
