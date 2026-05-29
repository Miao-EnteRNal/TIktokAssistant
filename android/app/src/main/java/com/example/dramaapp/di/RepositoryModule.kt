package com.example.dramaapp.di

import com.example.dramaapp.data.repository.AuthRepositoryImpl
import com.example.dramaapp.data.repository.CommentRepositoryImpl
import com.example.dramaapp.data.repository.DanmakuRepositoryImpl
import com.example.dramaapp.data.repository.VideoRepositoryImpl
import com.example.dramaapp.data.repository.HighlightRepositoryImpl
import com.example.dramaapp.data.repository.InteractionRepositoryImpl
import com.example.dramaapp.data.repository.BranchRepositoryImpl
import com.example.dramaapp.data.repository.LikeRepositoryImpl
import com.example.dramaapp.domain.repository.AuthRepository
import com.example.dramaapp.domain.repository.CommentRepository
import com.example.dramaapp.domain.repository.DanmakuRepository
import com.example.dramaapp.domain.repository.VideoRepository
import com.example.dramaapp.domain.repository.HighlightRepository
import com.example.dramaapp.domain.repository.InteractionRepository
import com.example.dramaapp.domain.repository.BranchRepository
import com.example.dramaapp.domain.repository.LikeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindVideoRepository(impl: VideoRepositoryImpl): VideoRepository

    @Binds
    @Singleton
    abstract fun bindHighlightRepository(impl: HighlightRepositoryImpl): HighlightRepository

    @Binds
    @Singleton
    abstract fun bindInteractionRepository(impl: InteractionRepositoryImpl): InteractionRepository

    @Binds
    @Singleton
    abstract fun bindBranchRepository(impl: BranchRepositoryImpl): BranchRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindCommentRepository(impl: CommentRepositoryImpl): CommentRepository

    @Binds
    @Singleton
    abstract fun bindDanmakuRepository(impl: DanmakuRepositoryImpl): DanmakuRepository

    @Binds
    @Singleton
    abstract fun bindLikeRepository(impl: LikeRepositoryImpl): LikeRepository
}
