package com.example.dramaapp.data.repository

import com.example.dramaapp.data.remote.api.SeriesApi
import com.example.dramaapp.data.remote.dto.SeriesDto
import com.example.dramaapp.data.remote.dto.VideoDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SeriesRepository @Inject constructor(
    private val seriesApi: SeriesApi
) {
    suspend fun getAllSeries(): Result<List<SeriesDto>> {
        return try {
            val series = seriesApi.getAllSeries()
            Result.success(series)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSeriesById(seriesId: Long): Result<SeriesDto> {
        return try {
            val series = seriesApi.getSeriesById(seriesId)
            Result.success(series)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSeriesVideos(seriesId: Long): Result<List<VideoDto>> {
        return try {
            val videos = seriesApi.getSeriesVideos(seriesId)
            Result.success(videos)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
