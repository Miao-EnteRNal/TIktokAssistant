package com.example.dramaapp.ui.screen.seriesdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.data.remote.dto.SeriesDto
import com.example.dramaapp.data.remote.dto.VideoDto
import com.example.dramaapp.domain.usecase.GetSeriesVideosUseCase
import com.example.dramaapp.data.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeriesDetailViewModel @Inject constructor(
    private val getSeriesVideosUseCase: GetSeriesVideosUseCase,
    private val seriesRepository: SeriesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _series = MutableStateFlow<SeriesDto?>(null)
    val series: StateFlow<SeriesDto?> = _series.asStateFlow()

    fun loadSeriesDetail(seriesId: Long) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading

            // 并行加载短剧信息和集数列表
            kotlinx.coroutines.async {
                seriesRepository.getSeriesById(seriesId)
                    .onSuccess { series ->
                        _series.value = series
                    }
            }

            getSeriesVideosUseCase(seriesId)
                .onSuccess { videos ->
                    _uiState.value = UiState.Success(videos)
                }
                .onFailure { error ->
                    _uiState.value = UiState.Error(error.message ?: "加载失败")
                }
        }
    }

    sealed class UiState {
        data object Loading : UiState()
        data class Success(val videos: List<VideoDto>) : UiState()
        data class Error(val message: String) : UiState()
    }
}