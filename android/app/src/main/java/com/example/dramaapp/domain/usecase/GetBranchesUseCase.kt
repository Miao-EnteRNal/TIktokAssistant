package com.example.dramaapp.domain.usecase

import com.example.dramaapp.domain.model.Branch
import com.example.dramaapp.domain.repository.BranchRepository
import javax.inject.Inject

class GetBranchesUseCase @Inject constructor(
    private val repository: BranchRepository
) {
    suspend operator fun invoke(videoId: Long): Result<List<Branch>> {
        return repository.getBranches(videoId)
    }
}