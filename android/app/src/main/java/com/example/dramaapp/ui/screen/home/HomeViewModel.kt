package com.example.dramaapp.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.data.remote.dto.SeriesDto
import com.example.dramaapp.domain.usecase.GetSeriesListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getSeriesListUseCase: GetSeriesListUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _isSearchMode = MutableStateFlow(false)
    val isSearchMode: StateFlow<Boolean> = _isSearchMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        loadSeries()
    }

    private fun loadSeries() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            getSeriesListUseCase()
                .onSuccess { series ->
                    _uiState.value = UiState.Success(series)
                }
                .onFailure { error ->
                    _uiState.value = UiState.Error(error.message ?: "加载失败")
                }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            getSeriesListUseCase()
                .onSuccess { series ->
                    _uiState.value = UiState.Success(series)
                }
                .onFailure { error ->
                    _uiState.value = UiState.Error(error.message ?: "刷新失败")
                }
            _isRefreshing.value = false
        }
    }

    fun toggleSearchMode() {
        _isSearchMode.value = !_isSearchMode.value
        if (!_isSearchMode.value) {
            _searchQuery.value = ""
            loadSeries()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun search() {
        // 搜索功能暂时保留为空实现，当前版本加载所有短剧
        loadSeries()
    }

    fun retry() {
        loadSeries()
    }

    sealed class UiState {
        data object Loading : UiState()
        data class Success(val series: List<SeriesDto>) : UiState()
        data class Error(val message: String) : UiState()
    }
}
