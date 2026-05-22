package com.example.dramaapp.domain.repository

import com.example.dramaapp.domain.model.Branch
import com.example.dramaapp.domain.model.GeneratedContent

interface BranchRepository {
    suspend fun getBranches(videoId: Long): Result<List<Branch>>
    suspend fun generateContent(prompt: String, context: String, branchId: Long): Result<GeneratedContent>
}
