package com.example.dramaapp.domain.usecase

import com.example.dramaapp.domain.model.Video
import com.example.dramaapp.domain.repository.VideoRepository
import javax.inject.Inject

class GetVideoListUseCase @Inject constructor(
    private val repository: VideoRepository
) {
    suspend operator fun invoke(): Result<List<Video>> {
        return repository.getVideoList()
    }
}