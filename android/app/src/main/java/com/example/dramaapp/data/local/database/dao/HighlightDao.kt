package com.example.dramaapp.data.local.database.dao

import androidx.room.*
import com.example.dramaapp.data.local.database.entity.HighlightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HighlightDao {
    @Query("SELECT * FROM highlights WHERE videoId = :videoId ORDER BY timestamp ASC")
    fun getHighlightsByVideoId(videoId: Long): Flow<List<HighlightEntity>>

    @Query("SELECT * FROM highlights WHERE id = :id")
    suspend fun getHighlightById(id: Long): HighlightEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: HighlightEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlights(highlights: List<HighlightEntity>)

    @Query("DELETE FROM highlights WHERE videoId = :videoId")
    suspend fun deleteHighlightsByVideoId(videoId: Long)

    @Query("DELETE FROM highlights")
    suspend fun deleteAllHighlights()

    @Transaction
    suspend fun replaceHighlightsForVideo(videoId: Long, highlights: List<HighlightEntity>) {
        deleteHighlightsByVideoId(videoId)
        insertHighlights(highlights)
    }
}
