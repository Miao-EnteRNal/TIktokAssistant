package com.example.dramaapp.ui.screen.player

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.data.local.UserPreferences
import com.example.dramaapp.domain.model.Danmaku
import com.example.dramaapp.domain.model.DanmakuSize
import com.example.dramaapp.domain.model.Comment
import com.example.dramaapp.domain.repository.DanmakuRepository
import com.example.dramaapp.domain.repository.CommentRepository
import com.example.dramaapp.domain.repository.LikeRepository
import com.example.dramaapp.domain.repository.LikeResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "FullPlayerViewModel"

@HiltViewModel
class FullPlayerViewModel @Inject constructor(
    private val danmakuRepository: DanmakuRepository,
    private val commentRepository: CommentRepository,
    private val likeRepository: LikeRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    // Danmaku state
    private val _danmakuList = MutableStateFlow<List<Danmaku>>(emptyList())
    val danmakuList: StateFlow<List<Danmaku>> = _danmakuList.asStateFlow()

    // Comments state
    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    // Comment count
    private val _commentCount = MutableStateFlow(0)
    val commentCount: StateFlow<Int> = _commentCount.asStateFlow()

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

    // Like state
    private val _isLiked = MutableStateFlow(false)
    val isLiked: StateFlow<Boolean> = _isLiked.asStateFlow()

    private val _likeCount = MutableStateFlow(0L)
    val likeCount: StateFlow<Long> = _likeCount.asStateFlow()

    private val _isLoadingLike = MutableStateFlow(false)
    val isLoadingLike: StateFlow<Boolean> = _isLoadingLike.asStateFlow()

    // 当前用户信息
    private val _currentUserId = MutableStateFlow<Long?>(null)
    val currentUserId: StateFlow<Long?> = _currentUserId.asStateFlow()

    private val _currentUsername = MutableStateFlow<String?>(null)
    val currentUsername: StateFlow<String?> = _currentUsername.asStateFlow()

    private val _currentAvatarUrl = MutableStateFlow<String?>(null)
    val currentAvatarUrl: StateFlow<String?> = _currentAvatarUrl.asStateFlow()

    private var danmakuStreamJob: kotlinx.coroutines.Job? = null

    init {
        loadCurrentUser()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            _currentUserId.value = userPreferences.userId.first()
            _currentUsername.value = userPreferences.username.first()
            _currentAvatarUrl.value = userPreferences.avatarUrl.first()
            Log.d(TAG, "loadCurrentUser: userId=${_currentUserId.value}, username=${_currentUsername.value}")
        }
    }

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

            Log.d(TAG, "loadComments: videoId=$videoId")
            val result = commentRepository.getComments(videoId)

            result.onSuccess { comments ->
                Log.d(TAG, "loadComments success: ${comments.size} comments")
                _comments.value = comments
                _commentCount.value = comments.size
                _isLoadingComments.value = false
            }.onFailure { error ->
                Log.e(TAG, "loadComments failed: ${error.message}")
                _commentError.value = error.message ?: "Failed to load comments"
                _isLoadingComments.value = false
            }
        }
    }

    /**
     * Send a new comment or reply
     */
    fun sendComment(
        videoId: Long,
        userId: Long?,
        userName: String,
        avatarUrl: String?,
        content: String,
        parentId: Long? = null,
        replyToUserName: String? = null
    ) {
        viewModelScope.launch {
            // 使用传入的用户信息，如果没有则使用当前登录用户信息
            val actualUserId = userId ?: _currentUserId.value
            val actualUserName = userName.ifEmpty { _currentUsername.value ?: "匿名用户" }
            val actualAvatarUrl = avatarUrl ?: _currentAvatarUrl.value

            Log.d(TAG, "sendComment: videoId=$videoId, userId=$actualUserId, userName=$actualUserName, content=$content, parentId=$parentId")
            val result = commentRepository.createComment(
                videoId = videoId,
                userId = actualUserId,
                userName = actualUserName,
                avatarUrl = actualAvatarUrl,
                content = content,
                parentId = parentId,
                replyToUserName = replyToUserName
            )

            result.onSuccess { newComment ->
                Log.d(TAG, "sendComment success: commentId=${newComment.id}")
                // 总是重新加载评论列表以确保显示
                loadComments(videoId)
            }.onFailure { error ->
                Log.e(TAG, "sendComment failed: ${error.message}")
                _commentError.value = error.message ?: "Failed to send comment"
            }
        }
    }

    /**
     * Load like status for a specific video
     */
    fun loadLikeStatus(videoId: Long, userId: Long?) {
        if (userId == null) return
        viewModelScope.launch {
            _isLoadingLike.value = true

            // Get like status for current user (also returns count)
            val statusResult = likeRepository.getLikeStatus(videoId, userId)
            statusResult.onSuccess { likeResult ->
                _isLiked.value = likeResult.liked
                _likeCount.value = likeResult.likeCount
            }.onFailure { error ->
                Log.e(TAG, "loadLikeStatus failed: ${error.message}")
                // If status fails, still try to get count
                val countResult = likeRepository.getLikeCount(videoId)
                countResult.onSuccess { count ->
                    _likeCount.value = count
                }
            }

            _isLoadingLike.value = false
        }
    }

    /**
     * Toggle like for a video
     */
    fun toggleLike(videoId: Long, userId: Long?) {
        if (userId == null) return
        viewModelScope.launch {
            _isLoadingLike.value = true

            val result = likeRepository.toggleLike(videoId, userId)
            result.onSuccess { likeResult ->
                _isLiked.value = likeResult.liked
                _likeCount.value = likeResult.likeCount
                Log.d(TAG, "toggleLike success: isLiked=${likeResult.liked}, count=${likeResult.likeCount}")
            }.onFailure { error ->
                Log.e(TAG, "toggleLike failed: ${error.message}")
            }

            _isLoadingLike.value = false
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
     * Clear errors
     */
    fun clearErrors() {
        _danmakuError.value = null
        _commentError.value = null
    }
}