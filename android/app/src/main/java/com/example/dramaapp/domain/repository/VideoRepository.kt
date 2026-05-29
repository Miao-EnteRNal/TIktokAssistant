package com.example.dramaapp.domain.repository

import com.example.dramaapp.domain.model.Video

interface VideoRepository {
    suspend fun getVideoList(): Result<List<Video>>
    suspend fun getVideo(id: Long): Result<Video>
    suspend fun getVideosBySeriesId(seriesId: Long): Result<List<Video>>
    suspend fun searchVideos(keyword: String): Result<List<Video>>
}