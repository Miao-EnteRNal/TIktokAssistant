package com.example.dramaapp.domain.usecase

import com.example.dramaapp.domain.model.Video
import com.example.dramaapp.domain.repository.VideoRepository
import javax.inject.Inject

class GetVideoUseCase @Inject constructor(
    private val repository: VideoRepository
) {
    suspend operator fun invoke(id: Long): Result<Video> {
        return repository.getVideo(id)
    }
}