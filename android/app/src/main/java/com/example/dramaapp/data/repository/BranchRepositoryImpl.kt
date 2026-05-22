package com.example.dramaapp.data.repository

import com.example.dramaapp.data.remote.api.BranchApi
import com.example.dramaapp.data.remote.dto.GenerateContentRequestDto
import com.example.dramaapp.domain.model.Branch
import com.example.dramaapp.domain.model.GeneratedContent
import com.example.dramaapp.domain.model.toBranchList
import com.example.dramaapp.domain.repository.BranchRepository
import javax.inject.Inject

class BranchRepositoryImpl @Inject constructor(
    private val branchApi: BranchApi
) : BranchRepository {

    override suspend fun getBranches(videoId: Long): Result<List<Branch>> {
        return try {
            val branches = branchApi.getBranchesByVideoId(videoId).toBranchList()
            Result.success(branches)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun generateContent(prompt: String, context: String, branchId: Long): Result<GeneratedContent> {
        return try {
            val request = GenerateContentRequestDto(prompt, context, branchId)
            val response = branchApi.generateContent(request)
            Result.success(GeneratedContent(response.content, response.type))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
