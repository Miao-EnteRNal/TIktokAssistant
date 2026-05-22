package com.example.dramaapp.di

import androidx.room.Room
import com.example.dramaapp.data.local.database.AppDatabase
import com.example.dramaapp.data.local.datasource.LocalDataSource
import com.example.dramaapp.data.local.database.dao.HighlightDao
import com.example.dramaapp.data.local.database.dao.VideoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(context: android.content.Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "drama_app_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideVideoDao(database: AppDatabase): VideoDao {
        return database.videoDao()
    }

    @Provides
    @Singleton
    fun provideHighlightDao(database: AppDatabase): HighlightDao {
        return database.highlightDao()
    }

    @Provides
    @Singleton
    fun provideLocalDataSource(videoDao: VideoDao, highlightDao: HighlightDao): LocalDataSource {
        return LocalDataSource(videoDao, highlightDao)
    }
}