package com.example.dramaapp.di

import com.example.dramaapp.domain.usecase.GetVideoListUseCase
import com.example.dramaapp.domain.usecase.GetVideoUseCase
import com.example.dramaapp.domain.usecase.GetHighlightsUseCase
import com.example.dramaapp.domain.usecase.CreateInteractionUseCase
import com.example.dramaapp.domain.usecase.GetBranchesUseCase
import com.example.dramaapp.domain.usecase.GenerateContentUseCase
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule