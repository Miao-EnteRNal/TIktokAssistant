package com.example.dramaapp.domain.usecase

import com.example.dramaapp.domain.model.GeneratedContent
import com.example.dramaapp.domain.repository.BranchRepository
import javax.inject.Inject

class GenerateContentUseCase @Inject constructor(
    private val branchRepository: BranchRepository
) {
    suspend operator fun invoke(prompt: String, context: String, branchId: Long): Result<GeneratedContent> {
        return branchRepository.generateContent(prompt, context, branchId)
    }
}