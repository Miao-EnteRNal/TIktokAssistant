package com.example.dramaapp.domain.usecase

import com.example.dramaapp.data.remote.dto.VideoDto
import com.example.dramaapp.data.repository.SeriesRepository
import javax.inject.Inject

class GetSeriesVideosUseCase @Inject constructor(
    private val seriesRepository: SeriesRepository
) {
    suspend operator fun invoke(seriesId: Long): Result<List<VideoDto>> {
        return seriesRepository.getSeriesVideos(seriesId)
    }
}
