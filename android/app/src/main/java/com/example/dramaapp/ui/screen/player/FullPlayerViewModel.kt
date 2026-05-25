package com.example.dramaapp.ui.screen.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.domain.model.Danmaku
import com.example.dramaapp.domain.model.DanmakuSize
import com.example.dramaapp.domain.model.Comment
import com.example.dramaapp.domain.repository.DanmakuRepository
import com.example.dramaapp.domain.repository.CommentRepository
import com.example.dramaapp.ui.components.CommentSortType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FullPlayerViewModel @Inject constructor(
    private val danmakuRepository: DanmakuRepository,
    private val commentRepository: CommentRepository
) : ViewModel() {

    // Danmaku state
    private val _danmakuList = MutableStateFlow<List<Danmaku>>(emptyList())
    val danmakuList: StateFlow<List<Danmaku>> = _danmakuList.asStateFlow()

    // Comments state
    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    // Comment count
    private val _commentCount = MutableStateFlow(0L)
    val commentCount: StateFlow<Long> = _commentCount.asStateFlow()

    // Danmaku visibility
    private val _isDanmakuVisible = MutableStateFlow(true)
    val isDanmakuVisible: StateFlow<Boolean> = _isDanmakuVisible.asStateFlow()

    // Danmaku size
    private val _danmakuSize = MutableStateFlow(DanmakuSize.MEDIUM)
    val danmakuSize: StateFlow<DanmakuSize> = _danmakuSize.asStateFlow()

    // Danmaku transparency
    private val _danmakuTransparency = MutableStateFlow(1f)
    val danmakuTransparency: StateFlow<Float> = _danmakuTransparency.asStateFlow()

    // Show danmaku control panel
    private val _showDanmakuControl = MutableStateFlow(false)
    val showDanmakuControl: StateFlow<Boolean> = _showDanmakuControl.asStateFlow()

    // Show comments sheet
    private val _showComments = MutableStateFlow(false)
    val showComments: StateFlow<Boolean> = _showComments.asStateFlow()

    // Current sort type for comments
    private val _currentCommentSort = MutableStateFlow(CommentSortType.HOT)
    val currentCommentSort: StateFlow<CommentSortType> = _currentCommentSort.asStateFlow()

    // Loading states
    private val _isLoadingDanmaku = MutableStateFlow(false)
    val isLoadingDanmaku: StateFlow<Boolean> = _isLoadingDanmaku.asStateFlow()

    private val _isLoadingComments = MutableStateFlow(false)
    val isLoadingComments: StateFlow<Boolean> = _isLoadingComments.asStateFlow()

    // Error states
    private val _danmakuError = MutableStateFlow<String?>(null)
    val danmakuError: StateFlow<String?> = _danmakuError.asStateFlow()

    private val _commentError = MutableStateFlow<String?>(null)
    val commentError: StateFlow<String?> = _commentError.asStateFlow()

    private var danmakuStreamJob: kotlinx.coroutines.Job? = null

    /**
     * Load danmaku for a specific video
     */
    fun loadDanmaku(videoId: Long) {
        viewModelScope.launch {
            _isLoadingDanmaku.value = true
            _danmakuError.value = null

            val result = danmakuRepository.getDanmaku(videoId)

            result.onSuccess { danmaku ->
                _danmakuList.value = danmaku
                _isLoadingDanmaku.value = false
            }.onFailure { error ->
                _danmakuError.value = error.message ?: "Failed to load danmaku"
                _isLoadingDanmaku.value = false
            }
        }
    }

    /**
     * Start observing danmaku stream for real-time updates
     */
    fun startDanmakuStream(videoId: Long) {
        // Cancel any existing stream job
        danmakuStreamJob?.cancel()
        danmakuStreamJob = viewModelScope.launch {
            danmakuRepository.observeDanmaku(videoId).collect { newDanmaku ->
                _danmakuList.update { currentList ->
                    currentList + newDanmaku
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        danmakuStreamJob?.cancel()
    }

    /**
     * Send a new danmaku
     */
    fun sendDanmaku(
        videoId: Long,
        userId: Long,
        content: String,
        timestamp: Long
    ) {
        viewModelScope.launch {
            val result = danmakuRepository.createDanmaku(
                videoId = videoId,
                userId = userId,
                content = content,
                color = "#FFFFFF", // Default white color
                fontSize = _danmakuSize.value,
                timestamp = timestamp,
                positionY = (0..480).random().toFloat() // Random Y position
            )

            result.onFailure { error ->
                _danmakuError.value = error.message ?: "Failed to send danmaku"
            }
        }
    }

    /**
     * Load comments for a specific video
     */
    fun loadComments(videoId: Long) {
        viewModelScope.launch {
            _isLoadingComments.value = true
            _commentError.value = null

            val sort = when (_currentCommentSort.value) {
                CommentSortType.HOT -> "hot"
                CommentSortType.NEWEST -> "newest"
            }

            val result = commentRepository.getComments(videoId, sort)

            result.onSuccess { comments ->
                _comments.value = comments
                _commentCount.value = comments.size.toLong()
                _isLoadingComments.value = false
            }.onFailure { error ->
                _commentError.value = error.message ?: "Failed to load comments"
                _isLoadingComments.value = false
            }
        }
    }

    /**
     * Send a new comment
     */
    fun sendComment(
        videoId: Long,
        userId: Long,
        content: String
    ) {
        viewModelScope.launch {
            val result = commentRepository.createComment(
                videoId = videoId,
                userId = userId,
                content = content
            )

            result.onSuccess { newComment ->
                _comments.update { currentComments ->
                    listOf(newComment) + currentComments
                }
                _commentCount.update { it + 1 }
            }.onFailure { error ->
                _commentError.value = error.message ?: "Failed to send comment"
            }
        }
    }

    /**
     * Like a comment
     */
    fun likeComment(commentId: Long) {
        viewModelScope.launch {
            val result = commentRepository.likeComment(commentId)

            result.onSuccess { updatedComment ->
                _comments.update { currentComments ->
                    currentComments.map { comment ->
                        if (comment.id == commentId) updatedComment else comment
                    }
                }
            }.onFailure { error ->
                _commentError.value = error.message ?: "Failed to like comment"
            }
        }
    }

    /**
     * Toggle danmaku visibility
     */
    fun toggleDanmakuVisibility() {
        _isDanmakuVisible.value = !_isDanmakuVisible.value
    }

    /**
     * Set danmaku size
     */
    fun setDanmakuSize(size: DanmakuSize) {
        _danmakuSize.value = size
    }

    /**
     * Set danmaku transparency
     */
    fun setDanmakuTransparency(value: Float) {
        _danmakuTransparency.value = value
    }

    /**
     * Toggle danmaku control panel visibility
     */
    fun toggleDanmakuControl() {
        _showDanmakuControl.value = !_showDanmakuControl.value
        // Close comments sheet if open
        if (_showDanmakuControl.value) {
            _showComments.value = false
        }
    }

    /**
     * Toggle comments sheet visibility
     */
    fun toggleComments() {
        _showComments.value = !_showComments.value
        // Close danmaku control if open
        if (_showComments.value) {
            _showDanmakuControl.value = false
        }
    }

    /**
     * Change comment sort type
     */
    fun changeCommentSort(sortType: CommentSortType) {
        _currentCommentSort.value = sortType
    }

    /**
     * Clear errors
     */
    fun clearErrors() {
        _danmakuError.value = null
        _commentError.value = null
    }
}