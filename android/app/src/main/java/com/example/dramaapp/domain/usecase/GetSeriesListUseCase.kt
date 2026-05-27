package com.example.dramaapp.domain.usecase

import com.example.dramaapp.data.remote.dto.SeriesDto
import com.example.dramaapp.data.repository.SeriesRepository
import javax.inject.Inject

class GetSeriesListUseCase @Inject constructor(
    private val seriesRepository: SeriesRepository
) {
    suspend operator fun invoke(): Result<List<SeriesDto>> {
        return seriesRepository.getAllSeries()
    }
}
