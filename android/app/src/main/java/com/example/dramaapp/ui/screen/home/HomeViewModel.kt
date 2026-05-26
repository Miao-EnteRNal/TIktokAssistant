package com.example.dramaapp.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.domain.model.Video
import com.example.dramaapp.domain.usecase.GetVideoListUseCase
import com.example.dramaapp.domain.usecase.SearchVideosUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getVideoListUseCase: GetVideoListUseCase,
    private val searchVideosUseCase: SearchVideosUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _isSearchMode = MutableStateFlow(false)
    val isSearchMode: StateFlow<Boolean> = _isSearchMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    sealed class UiState {
        object Loading : UiState()
        data class Success(val videos: List<Video>) : UiState()
        data class Error(val message: String) : UiState()
    }

    init {
        loadVideos()
    }

    fun loadVideos() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            getVideoListUseCase()
                .onSuccess { videos ->
                    _uiState.value = UiState.Success(videos)
                }
                .onFailure { error ->
                    _uiState.value = UiState.Error(error.message ?: "Unknown error")
                }
        }
    }

    fun toggleSearchMode() {
        _isSearchMode.value = !_isSearchMode.value
        if (!_isSearchMode.value) {
            // Exit search mode - reload all videos
            _searchQuery.value = ""
            loadVideos()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun search() {
        val query = _searchQuery.value.trim()
        if (query.isEmpty()) {
            loadVideos()
            return
        }

        viewModelScope.launch {
            _uiState.value = UiState.Loading
            searchVideosUseCase(query)
                .onSuccess { videos ->
                    _uiState.value = UiState.Success(videos)
                }
                .onFailure { error ->
                    _uiState.value = UiState.Error(error.message ?: "Search failed")
                }
        }
    }

    fun retry() {
        loadVideos()
    }
}
