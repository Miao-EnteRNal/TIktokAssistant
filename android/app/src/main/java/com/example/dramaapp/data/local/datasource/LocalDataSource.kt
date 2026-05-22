package com.example.dramaapp.data.local.datasource

import com.example.dramaapp.data.local.database.dao.HighlightDao
import com.example.dramaapp.data.local.database.dao.VideoDao
import com.example.dramaapp.data.local.database.entity.HighlightEntity
import com.example.dramaapp.data.local.database.entity.VideoEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalDataSource @Inject constructor(
    private val videoDao: VideoDao,
    private val highlightDao: HighlightDao
) {
    // Video operations
    fun getAllVideos(): Flow<List<VideoEntity>> = videoDao.getAllVideos()

    suspend fun getVideoById(id: Long): VideoEntity? = videoDao.getVideoById(id)

    suspend fun getVideosBySeriesId(seriesId: Long): List<VideoEntity> =
        videoDao.getVideosBySeriesId(seriesId)

    suspend fun insertVideos(videos: List<VideoEntity>) = videoDao.insertVideos(videos)

    suspend fun insertVideo(video: VideoEntity) = videoDao.insertVideo(video)

    suspend fun deleteAllVideos() = videoDao.deleteAllVideos()

    fun getVideoByIdFlow(id: Long): Flow<VideoEntity?> = videoDao.getVideoByIdFlow(id)

    // Highlight operations
    fun getHighlightsByVideoId(videoId: Long): Flow<List<HighlightEntity>> =
        highlightDao.getHighlightsByVideoId(videoId)

    suspend fun getHighlightById(id: Long): HighlightEntity? = highlightDao.getHighlightById(id)

    suspend fun insertHighlights(highlights: List<HighlightEntity>) =
        highlightDao.insertHighlights(highlights)

    suspend fun replaceHighlightsForVideo(videoId: Long, highlights: List<HighlightEntity>) =
        highlightDao.replaceHighlightsForVideo(videoId, highlights)

    suspend fun deleteHighlightsByVideoId(videoId: Long) =
        highlightDao.deleteHighlightsByVideoId(videoId)

    suspend fun deleteAllHighlights() = highlightDao.deleteAllHighlights()
}
