package com.example.dramaapp.di

import com.example.dramaapp.domain.usecase.GetVideoListUseCase
import com.example.dramaapp.domain.usecase.GetVideoUseCase
import com.example.dramaapp.domain.usecase.GetHighlightsUseCase
import com.example.dramaapp.domain.usecase.CreateInteractionUseCase
import com.example.dramaapp.domain.usecase.GetBranchesUseCase
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object UseCaseModule