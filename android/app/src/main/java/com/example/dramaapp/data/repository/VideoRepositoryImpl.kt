package com.example.dramaapp.data.repository

import com.example.dramaapp.data.local.database.entity.VideoEntity
import com.example.dramaapp.data.local.datasource.LocalDataSource
import com.example.dramaapp.data.remote.api.VideoApi
import com.example.dramaapp.domain.model.toVideo
import com.example.dramaapp.domain.model.toVideoList
import com.example.dramaapp.domain.repository.VideoRepository
import com.example.dramaapp.domain.model.Video
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class VideoRepositoryImpl @Inject constructor(
    private val videoApi: VideoApi,
    private val localDataSource: LocalDataSource
) : VideoRepository {

    override suspend fun getVideoList(): Result<List<Video>> {
        return try {
            // Try to fetch from remote
            val remoteVideos = videoApi.getAllVideos().toVideoList()

            // Save to local database
            val videoEntities = remoteVideos.map { video ->
                VideoEntity(
                    id = video.id,
                    seriesId = video.seriesId,
                    episode = video.episode,
                    title = video.title,
                    videoUrl = video.videoUrl,
                    duration = video.duration,
                    status = video.status,
                    createdAt = video.createdAt
                )
            }
            localDataSource.insertVideos(videoEntities)

            Result.success(remoteVideos)
        } catch (e: Exception) {
            // Fallback to local database if remote fails
            try {
                val localVideos = localDataSource.getAllVideos().first()
                val videos = localVideos.map { entity ->
                    Video(
                        id = entity.id,
                        seriesId = entity.seriesId,
                        episode = entity.episode,
                        title = entity.title,
                        videoUrl = entity.videoUrl,
                        duration = entity.duration,
                        status = entity.status,
                        createdAt = entity.createdAt
                    )
                }
                if (videos.isEmpty()) {
                    Result.failure(e)
                } else {
                    Result.success(videos)
                }
            } catch (localError: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getVideo(id: Long): Result<Video> {
        return try {
            // Try to fetch from remote
            val video = videoApi.getVideoById(id).toVideo()

            // Save to local database
            val videoEntity = VideoEntity(
                id = video.id,
                seriesId = video.seriesId,
                episode = video.episode,
                title = video.title,
                videoUrl = video.videoUrl,
                duration = video.duration,
                status = video.status,
                createdAt = video.createdAt
            )
            localDataSource.insertVideo(videoEntity)

            Result.success(video)
        } catch (e: Exception) {
            // Fallback to local database if remote fails
            try {
                val localVideo = localDataSource.getVideoById(id)
                if (localVideo != null) {
                    val video = Video(
                        id = localVideo.id,
                        seriesId = localVideo.seriesId,
                        episode = localVideo.episode,
                        title = localVideo.title,
                        videoUrl = localVideo.videoUrl,
                        duration = localVideo.duration,
                        status = localVideo.status,
                        createdAt = localVideo.createdAt
                    )
                    Result.success(video)
                } else {
                    Result.failure(e)
                }
            } catch (localError: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun searchVideos(keyword: String): Result<List<Video>> {
        return try {
            val searchResults = videoApi.searchVideos(keyword).toVideoList()
            Result.success(searchResults)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getVideosBySeriesId(seriesId: Long): Result<List<Video>> {
        return try {
            val videos = videoApi.getVideosBySeriesId(seriesId).toVideoList()
            Result.success(videos)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
