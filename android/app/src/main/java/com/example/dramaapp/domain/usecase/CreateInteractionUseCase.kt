package com.example.dramaapp.domain.usecase

import com.example.dramaapp.domain.model.Interaction
import com.example.dramaapp.domain.repository.InteractionRepository
import javax.inject.Inject

class CreateInteractionUseCase @Inject constructor(
    private val repository: InteractionRepository
) {
    suspend operator fun invoke(
        highlightId: Long,
        userId: Long,
        type: String,
        content: String?
    ): Result<Interaction> {
        return repository.createInteraction(highlightId, userId, type, content)
    }
}