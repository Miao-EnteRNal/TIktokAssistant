package com.example.dramaapp.ui.screen.video

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.domain.model.Video
import com.example.dramaapp.domain.usecase.GetVideoListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VideoListViewModel @Inject constructor(
    private val getVideoListUseCase: GetVideoListUseCase
) : ViewModel() {

    sealed class UiState {
        object Loading : UiState()
        data class Success(val videos: List<Video>) : UiState()
        data class Error(val message: String) : UiState()
    }

    sealed class UiEvent {
        data class ShowSnackbar(val message: String) : UiEvent()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            loadVideos()
        }
    }

    private suspend fun loadVideos() {
        _uiState.value = UiState.Loading
        getVideoListUseCase()
            .onSuccess { videos ->
                if (videos.isEmpty()) {
                    _uiState.value = UiState.Success(emptyList())
                    _uiEvent.emit(UiEvent.ShowSnackbar("No videos available"))
                } else {
                    _uiState.value = UiState.Success(videos)
                }
            }
            .onFailure { exception ->
                val errorMessage = exception.message ?: "Unknown error occurred"
                _uiState.value = UiState.Error(errorMessage)
                _uiEvent.emit(UiEvent.ShowSnackbar("Failed to load videos: $errorMessage"))
            }
    }

    fun retry() {
        viewModelScope.launch {
            loadVideos()
        }
    }
}
