package com.example.dramaapp.ui.screen.videodetail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.data.local.UserPreferences
import com.example.dramaapp.domain.model.Video
import com.example.dramaapp.domain.model.Comment
import com.example.dramaapp.domain.repository.VideoRepository
import com.example.dramaapp.domain.repository.CommentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "VideoDetailViewModel"

@HiltViewModel
class VideoDetailViewModel @Inject constructor(
    private val videoRepository: VideoRepository,
    private val commentRepository: CommentRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _video = MutableStateFlow<Video?>(null)
    val video: StateFlow<Video?> = _video.asStateFlow()

    private val _videos = MutableStateFlow<List<Video>>(emptyList())
    val videos: StateFlow<List<Video>> = _videos.asStateFlow()

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // 评论状态
    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    private val _commentCount = MutableStateFlow(0)
    val commentCount: StateFlow<Int> = _commentCount.asStateFlow()

    private val _showComments = MutableStateFlow(false)
    val showComments: StateFlow<Boolean> = _showComments.asStateFlow()

    private val _commentError = MutableStateFlow<String?>(null)
    val commentError: StateFlow<String?> = _commentError.asStateFlow()

    // 当前用户信息
    private val _currentUserId = MutableStateFlow<Long?>(null)
    val currentUserId: StateFlow<Long?> = _currentUserId.asStateFlow()

    private val _currentUsername = MutableStateFlow<String?>(null)
    val currentUsername: StateFlow<String?> = _currentUsername.asStateFlow()

    private val _currentAvatarUrl = MutableStateFlow<String?>(null)
    val currentAvatarUrl: StateFlow<String?> = _currentAvatarUrl.asStateFlow()

    init {
        loadCurrentUser()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            _currentUserId.value = userPreferences.userId.first()
            _currentUsername.value = userPreferences.username.first()
            _currentAvatarUrl.value = userPreferences.avatarUrl.first()
            Log.d(TAG, "loadCurrentUser: userId=${_currentUserId.value}, username=${_currentUsername.value}, avatarUrl=${_currentAvatarUrl.value}")
        }
    }

    fun loadVideo(videoId: Long) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            videoRepository.getVideo(videoId)
                .onSuccess { video ->
                    _video.value = video
                    _uiState.value = UiState.Success

                    video?.seriesId?.let { seriesId ->
                        loadVideosBySeries(seriesId)
                    }

                    video?.id?.let { vId ->
                        loadComments(vId)
                    }
                }
                .onFailure { error ->
                    _uiState.value = UiState.Error(error.message ?: "加载失败")
                }
        }
    }

    private suspend fun loadVideosBySeries(seriesId: Long) {
        videoRepository.getVideosBySeriesId(seriesId)
            .onSuccess { videoList ->
                _videos.value = videoList.sortedBy { it.episode }
            }
    }

    fun switchToEpisode(episode: Int) {
        val targetVideo = _videos.value.find { it.episode == episode }
        if (targetVideo != null && targetVideo.id != _video.value?.id) {
            _video.value = targetVideo
            // 切换视频时加载新视频的评论
            loadComments(targetVideo.id)
        }
    }

    fun loadComments(videoId: Long) {
        viewModelScope.launch {
            Log.d(TAG, "loadComments: videoId=$videoId")
            val result = commentRepository.getComments(videoId)
            result.onSuccess { comments ->
                Log.d(TAG, "loadComments success: ${comments.size} comments")
                _comments.value = comments
                _commentCount.value = comments.size
            }.onFailure { error ->
                Log.e(TAG, "loadComments failed: ${error.message}")
                _commentError.value = error.message ?: "加载评论失败"
            }
        }
    }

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

            Log.d(TAG, "sendComment: videoId=$videoId, userId=$actualUserId, userName=$actualUserName, content=$content")
            val result = commentRepository.createComment(
                videoId = videoId,
                userId = actualUserId,
                userName = actualUserName,
                avatarUrl = actualAvatarUrl,
                content = content,
                parentId = parentId,
                replyToUserName = replyToUserName
            )

            result.onSuccess { comment ->
                Log.d(TAG, "sendComment success: commentId=${comment.id}")
                loadComments(videoId)
            }.onFailure { error ->
                Log.e(TAG, "sendComment failed: ${error.message}")
                _commentError.value = error.message ?: "发送评论失败"
            }
        }
    }

    fun toggleComments() {
        _showComments.value = !_showComments.value
        Log.d(TAG, "toggleComments: showComments=${_showComments.value}")
    }

    fun clearCommentError() {
        _commentError.value = null
    }

    sealed class UiState {
        data object Loading : UiState()
        data object Success : UiState()
        data class Error(val message: String) : UiState()
    }
}