package com.example.dramaapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.dramaapp.data.local.database.dao.HighlightDao
import com.example.dramaapp.data.local.database.dao.VideoDao
import com.example.dramaapp.data.local.database.entity.HighlightEntity
import com.example.dramaapp.data.local.database.entity.VideoEntity

@Database(
    entities = [
        VideoEntity::class,
        HighlightEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao
    abstract fun highlightDao(): HighlightDao
}
