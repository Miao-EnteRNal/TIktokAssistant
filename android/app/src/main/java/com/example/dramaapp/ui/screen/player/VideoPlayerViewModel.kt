package com.example.dramaapp.ui.screen.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.domain.model.Branch
import com.example.dramaapp.domain.model.GeneratedContent
import com.example.dramaapp.domain.model.Highlight
import com.example.dramaapp.domain.model.Video
import com.example.dramaapp.domain.usecase.GenerateContentUseCase
import com.example.dramaapp.domain.usecase.GetBranchesUseCase
import com.example.dramaapp.domain.usecase.GetHighlightsUseCase
import com.example.dramaapp.domain.usecase.GetVideoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VideoPlayerViewModel @Inject constructor(
    private val getVideoUseCase: GetVideoUseCase,
    private val getHighlightsUseCase: GetHighlightsUseCase,
    private val getBranchesUseCase: GetBranchesUseCase,
    private val generateContentUseCase: GenerateContentUseCase
) : ViewModel() {

    data class UiState(
        val video: Video? = null,
        val highlights: List<Highlight> = emptyList(),
        val branches: List<Branch> = emptyList(),
        val currentHighlight: Highlight? = null,
        val currentBranch: Branch? = null,
        val isPlaying: Boolean = false,
        val currentPosition: Long = 0L,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    sealed class UiEvent {
        data class ShowError(val message: String) : UiEvent()
        data class ShowSnackbar(val message: String) : UiEvent()
    }

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val _generatedContent = MutableStateFlow<GeneratedContent?>(null)
    val generatedContent: StateFlow<GeneratedContent?> = _generatedContent.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    fun loadVideo(id: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            // Load video
            getVideoUseCase(id)
                .onSuccess { video ->
                    _uiState.value = _uiState.value.copy(video = video)
                }
                .onFailure { exception ->
                    val errorMessage = exception.message ?: "Failed to load video"
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = errorMessage
                    )
                    _uiEvent.emit(UiEvent.ShowError(errorMessage))
                    return@launch
                }

            // Load highlights
            getHighlightsUseCase(id)
                .onSuccess { highlights ->
                    _uiState.value = _uiState.value.copy(highlights = highlights)
                    if (highlights.isEmpty()) {
                        _uiEvent.emit(UiEvent.ShowSnackbar("No highlights for this video"))
                    }
                }
                .onFailure { exception ->
                    // Continue even if highlights fail
                    _uiEvent.emit(UiEvent.ShowSnackbar("Failed to load highlights: ${exception.message}"))
                }

            // Load branches
            getBranchesUseCase(id)
                .onSuccess { branches ->
                    _uiState.value = _uiState.value.copy(
                        branches = branches,
                        isLoading = false
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    _uiEvent.emit(UiEvent.ShowSnackbar("Failed to load branches: ${exception.message}"))
                }
        }
    }

    fun retry(id: Long) {
        loadVideo(id)
    }

    fun generateBranchContent(prompt: String, context: String, branchId: Long) {
        viewModelScope.launch {
            _isGenerating.value = true
            val result = generateContentUseCase.invoke(prompt, context, branchId)
            _isGenerating.value = false
            if (result.isSuccess) {
                _generatedContent.value = result.getOrNull()
            } else {
                _uiEvent.emit(UiEvent.ShowError("Failed to generate content: ${result.exceptionOrNull()?.message}"))
            }
        }
    }

    fun clearGeneratedContent() {
        _generatedContent.value = null
    }

    fun onPlaybackPositionChanged(positionMs: Long) {
        val positionSeconds = positionMs / 1000

        // Check for highlight matches (within 1 second tolerance)
        val matchedHighlight = _uiState.value.highlights.find { highlight ->
            val highlightSeconds = highlight.timestamp / 1000
            kotlin.math.abs(highlightSeconds - positionSeconds) <= 1
        }

        // Check for branch matches (within 1 second tolerance)
        val matchedBranch = _uiState.value.branches.find { branch ->
            val branchSeconds = branch.timestamp / 1000
            kotlin.math.abs(branchSeconds - positionSeconds) <= 1
        }

        _uiState.value = _uiState.value.copy(
            currentPosition = positionMs,
            currentHighlight = matchedHighlight ?: _uiState.value.currentHighlight,
            currentBranch = matchedBranch ?: _uiState.value.currentBranch
        )
    }

    fun clearCurrentHighlight() {
        _uiState.value = _uiState.value.copy(currentHighlight = null)
    }

    fun clearCurrentBranch() {
        _uiState.value = _uiState.value.copy(currentBranch = null)
    }
}
