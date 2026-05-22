package com.example.dramaapp.ui.screen.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.data.remote.sse.InteractionSseClient
import com.example.dramaapp.domain.model.InteractionStats
import com.example.dramaapp.domain.usecase.CreateInteractionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InteractionViewModel @Inject constructor(
    private val createInteractionUseCase: CreateInteractionUseCase,
    private val interactionSseClient: InteractionSseClient
) : ViewModel() {

    sealed class UiEvent {
        data class ShowError(val message: String) : UiEvent()
        data class ShowSnackbar(val message: String) : UiEvent()
    }

    private val _interactionCount = MutableStateFlow(0L)
    val interactionCount: StateFlow<Long> = _interactionCount.asStateFlow()

    private val _isInteracting = MutableStateFlow(false)
    val isInteracting: StateFlow<Boolean> = _isInteracting.asStateFlow()

    private val _interactionStats = MutableStateFlow<Map<Long, InteractionStats>>(emptyMap())
    val interactionStats: StateFlow<Map<Long, InteractionStats>> = _interactionStats.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var sseJob: Job? = null

    fun createInteraction(
        highlightId: Long,
        userId: Long,
        type: String,
        content: String?
    ) {
        viewModelScope.launch {
            _isInteracting.value = true

            createInteractionUseCase(
                highlightId = highlightId,
                userId = userId,
                type = type,
                content = content
            )
                .onSuccess {
                    _interactionCount.value = _interactionCount.value + 1
                }
                .onFailure { exception ->
                    _uiEvent.emit(UiEvent.ShowError("Failed to create interaction: ${exception.message}"))
                }

            _isInteracting.value = false
        }
    }

    fun connectSse(videoId: Long) {
        sseJob?.cancel()
        sseJob = viewModelScope.launch {
            interactionSseClient.connect(videoId).collect { stats ->
                _interactionStats.update { it + (stats.highlightId to stats) }
            }
        }
    }

    fun disconnectSse() {
        sseJob?.cancel()
        sseJob = null
    }

    override fun onCleared() {
        super.onCleared()
        disconnectSse()
    }
}
