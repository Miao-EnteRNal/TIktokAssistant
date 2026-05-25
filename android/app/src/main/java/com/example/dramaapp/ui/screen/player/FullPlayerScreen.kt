package com.example.dramaapp.ui.screen.player

import android.view.ViewGroup
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.exoplayer2.ui.PlayerView
import com.example.dramaapp.player.ExoPlayerManager
import com.example.dramaapp.ui.components.CommentSheet
import com.example.dramaapp.ui.components.DanmakuControlExpanded
import com.example.dramaapp.ui.components.DanmakuOverlay
import com.example.dramaapp.ui.components.CommentSortType
import com.example.dramaapp.ui.theme.AppleBlue
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val CONTROLS_TIMEOUT_MS = 3000L

@Composable
fun FullPlayerScreen(
    videoId: Long,
    videoTitle: String,
    onBack: () -> Unit,
    viewModel: FullPlayerViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    // State from ViewModel
    val danmakuList by viewModel.danmakuList.collectAsState()
    val isDanmakuVisible by viewModel.isDanmakuVisible.collectAsState()
    val danmakuSize by viewModel.danmakuSize.collectAsState()
    val danmakuTransparency by viewModel.danmakuTransparency.collectAsState()
    val showDanmakuControl by viewModel.showDanmakuControl.collectAsState()
    val showComments by viewModel.showComments.collectAsState()
    val comments by viewModel.comments.collectAsState()
    val commentCount by viewModel.commentCount.collectAsState()
    val currentCommentSort by viewModel.currentCommentSort.collectAsState()

    // Local UI state
    var isPlaying by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()
    var controlsTimeoutJob by remember { mutableStateOf<Job?>(null) }

    // Initialize player with error handling
    val exoPlayer = remember {
        try {
            ExoPlayerManager.initializePlayer(context)
        } catch (e: Exception) {
            null
        }
    }

    // Load data on start
    LaunchedEffect(videoId) {
        viewModel.loadDanmaku(videoId)
        viewModel.startDanmakuStream(videoId)
        viewModel.loadComments(videoId)
    }

    // Auto-hide controls after 3 seconds
    LaunchedEffect(showControls) {
        if (showControls) {
            controlsTimeoutJob?.cancel()
            controlsTimeoutJob = coroutineScope.launch {
                delay(CONTROLS_TIMEOUT_MS)
                showControls = false
            }
        }
    }

    // Manage player lifecycle
    DisposableEffect(Unit) {
        exoPlayer?.let {
            ExoPlayerManager.play()
            isPlaying = true
        }

        onDispose {
            ExoPlayerManager.release()
            controlsTimeoutJob?.cancel()
        }
    }

    // Full-screen black background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // ExoPlayer view (full screen, no controller)
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    useController = false // Hide default controller
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Danmaku overlay
        DanmakuOverlay(
            danmakuList = danmakuList,
            isVisible = isDanmakuVisible,
            fontSize = danmakuSize,
            transparency = danmakuTransparency,
            modifier = Modifier.fillMaxSize()
        )

        // Tap area to show/hide controls
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    showControls = !showControls
                }
        )

        // Controls overlay (with animation)
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top bar: Back button + Title
                TopBar(
                    title = videoTitle,
                    onBackClick = {
                        ExoPlayerManager.pause()
                        onBack()
                    },
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Center: Play/Pause button
                CenterPlayButton(
                    isPlaying = isPlaying,
                    onPlayClick = {
                        ExoPlayerManager.play()
                        isPlaying = true
                    },
                    onPauseClick = {
                        ExoPlayerManager.pause()
                        isPlaying = false
                    },
                    modifier = Modifier.align(Alignment.Center)
                )

                // Bottom bar: Controls
                BottomControls(
                    isPlaying = isPlaying,
                    isDanmakuVisible = isDanmakuVisible,
                    commentCount = commentCount,
                    onPlayClick = {
                        ExoPlayerManager.play()
                        isPlaying = true
                    },
                    onPauseClick = {
                        ExoPlayerManager.pause()
                        isPlaying = false
                    },
                    onDanmakuToggle = {
                        viewModel.toggleDanmakuControl()
                    },
                    onCommentClick = {
                        viewModel.toggleComments()
                    },
                    onFullscreenClick = {
                        // Already in fullscreen, could exit fullscreen
                        ExoPlayerManager.pause()
                        onBack()
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        // Danmaku control panel
        AnimatedVisibility(
            visible = showDanmakuControl,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp)
        ) {
            DanmakuControlExpanded(
                isVisible = isDanmakuVisible,
                onVisibilityChange = { viewModel.toggleDanmakuVisibility() },
                fontSize = danmakuSize,
                onFontSizeChange = { viewModel.setDanmakuSize(it) },
                transparency = danmakuTransparency,
                onTransparencyChange = { viewModel.setDanmakuTransparency(it) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Comment bottom sheet
        CommentSheet(
            comments = comments,
            commentCount = commentCount,
            isVisible = showComments,
            onDismiss = { viewModel.toggleComments() },
            onSortChange = { sortType ->
                viewModel.changeCommentSort(sortType)
                viewModel.loadComments(videoId)
            },
            currentSort = currentCommentSort,
            onCommentSubmit = { content ->
                // TODO: Get actual userId from session
                viewModel.sendComment(videoId, 1L, content)
            },
            onLikeComment = { commentId ->
                viewModel.likeComment(commentId)
            },
            onReplyComment = { comment ->
                // Handle reply
            }
        )
    }
}

@Composable
private fun TopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.7f),
                        Color.Transparent
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Back button
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f))
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        // Video title
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CenterPlayButton(
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = { if (isPlaying) onPauseClick() else onPlayClick() },
        modifier = modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.3f))
    ) {
        Icon(
            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            contentDescription = if (isPlaying) "Pause" else "Play",
            tint = Color.White,
            modifier = Modifier.size(48.dp)
        )
    }
}

@Composable
private fun BottomControls(
    isPlaying: Boolean,
    isDanmakuVisible: Boolean,
    commentCount: Long,
    onPlayClick: () -> Unit,
    onPauseClick: () -> Unit,
    onDanmakuToggle: () -> Unit,
    onCommentClick: () -> Unit,
    onFullscreenClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.7f)
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Skip controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Skip Previous
            IconButton(
                onClick = { /* TODO: Skip to previous */ },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipPrevious,
                    contentDescription = "Skip Previous",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Play/Pause
            IconButton(
                onClick = { if (isPlaying) onPauseClick() else onPlayClick() },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            // Skip Next
            IconButton(
                onClick = { /* TODO: Skip to next */ },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipNext,
                    contentDescription = "Skip Next",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Right: Danmaku, Comment, Fullscreen
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Danmaku toggle
            IconButton(
                onClick = onDanmakuToggle,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isDanmakuVisible) AppleBlue.copy(alpha = 0.3f)
                        else Color.White.copy(alpha = 0.1f)
                    )
            ) {
                Icon(
                    imageVector = if (isDanmakuVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = if (isDanmakuVisible) "Hide Danmaku" else "Show Danmaku",
                    tint = if (isDanmakuVisible) AppleBlue else Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Comment button
            IconButton(
                onClick = onCommentClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Icon(
                    imageVector = Icons.Filled.ChatBubble,
                    contentDescription = "Comments",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Fullscreen button
            IconButton(
                onClick = onFullscreenClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Fullscreen,
                    contentDescription = "Fullscreen",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}