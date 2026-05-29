package com.example.dramaapp.ui.screen.player

import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout
import com.google.android.exoplayer2.ui.PlayerView
import com.example.dramaapp.ui.components.CommentSheet
import com.example.dramaapp.ui.components.DanmakuOverlay
import com.example.dramaapp.ui.theme.AppleBlue
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val CONTROLS_TIMEOUT_MS = 4000L

@Composable
fun FullPlayerScreen(
    videoId: Long,
    videoTitle: String,
    videoUrl: String,
    startPosition: Long = 0,
    onBack: () -> Unit,
    viewModel: FullPlayerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // State
    val danmakuList by viewModel.danmakuList.collectAsState()
    val isDanmakuVisible by viewModel.isDanmakuVisible.collectAsState()
    val danmakuSize by viewModel.danmakuSize.collectAsState()
    val danmakuTransparency by viewModel.danmakuTransparency.collectAsState()
    val showDanmakuControl by viewModel.showDanmakuControl.collectAsState()
    val showComments by viewModel.showComments.collectAsState()
    val comments by viewModel.comments.collectAsState()
    val commentCount by viewModel.commentCount.collectAsState()

    // 当前用户信息
    val currentUserId by viewModel.currentUserId.collectAsState()
    val currentUsername by viewModel.currentUsername.collectAsState()
    val currentAvatarUrl by viewModel.currentAvatarUrl.collectAsState()

    // Like state
    val isLiked by viewModel.isLiked.collectAsState()
    val likeCount by viewModel.likeCount.collectAsState()
    val isLoadingLike by viewModel.isLoadingLike.collectAsState()

    var isPlaying by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableStateOf(1.0f) }
    var isExiting by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }
    var currentPlaybackPosition by remember { mutableStateOf(0L) }
    var showDanmakuInput by remember { mutableStateOf(false) }
    var danmakuInputText by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    var controlsTimeoutJob by remember { mutableStateOf<Job?>(null) }
    var playbackPositionJob by remember { mutableStateOf<Job?>(null) }

    // ExoPlayer - managed by DisposableEffect
    var exoPlayer by remember { mutableStateOf<ExoPlayer?>(null) }

    // Handle back function
    fun handleBack() {
        if (isExiting) return
        isExiting = true
        exoPlayer?.playWhenReady = false
        onBack()
    }

    // Handle system back button - intercept and call handleBack
    BackHandler(enabled = !isExiting) {
        handleBack()
    }

    // Create and manage player lifecycle (combined with lifecycle management)
    DisposableEffect(videoUrl, startPosition, lifecycleOwner) {
        val player = ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri(videoUrl)
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
            if (startPosition > 0) {
                seekTo(startPosition)
            }
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }
            })
        }
        exoPlayer = player

        // Lifecycle observer for pause/resume
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    try {
                        player.playWhenReady = false
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                Lifecycle.Event.ON_START -> {
                    if (!isExiting) {
                        try {
                            player.playWhenReady = true
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            // Remove observer first, then cleanup
            lifecycleOwner.lifecycle.removeObserver(observer)
            controlsTimeoutJob?.cancel()
            playbackPositionJob?.cancel()
            try {
                player.playWhenReady = false
                player.stop()
                player.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            exoPlayer = null
        }
    }

    // Track playback position for danmaku synchronization
    LaunchedEffect(exoPlayer) {
        val player = exoPlayer ?: return@LaunchedEffect
        while (true) {
            delay(100) // Update every 100ms
            currentPlaybackPosition = player.currentPosition
        }
    }

    // Load data
    LaunchedEffect(videoId) {
        viewModel.loadDanmaku(videoId)
        viewModel.startDanmakuStream(videoId)
        viewModel.loadComments(videoId)
        viewModel.loadLikeStatus(videoId, currentUserId)
    }

    // Reload like status when userId changes
    LaunchedEffect(currentUserId) {
        currentUserId?.let { userId ->
            viewModel.loadLikeStatus(videoId, userId)
        }
    }

    // Auto-hide controls
    LaunchedEffect(showControls) {
        if (showControls) {
            controlsTimeoutJob?.cancel()
            controlsTimeoutJob = coroutineScope.launch {
                delay(CONTROLS_TIMEOUT_MS)
                showControls = false
            }
        }
    }

    // Main container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // When exiting, just show black screen - no early return!
        if (isExiting) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            )
        } else {
            // Video player - only when not exiting
            exoPlayer?.let { player ->
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            this.player = player
                            useController = false
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                Gravity.CENTER
                            )
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            keepScreenOn = true
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    update = { playerView ->
                        try {
                            if (playerView.player != player) {
                                playerView.player = player
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    },
                    onRelease = { playerView ->
                        try {
                            playerView.player = null
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                )
            }

            // Danmaku overlay
            if (isDanmakuVisible) {
                DanmakuOverlay(
                    danmakuList = danmakuList,
                    isVisible = isDanmakuVisible,
                    currentPlaybackPosition = currentPlaybackPosition,
                    fontSize = danmakuSize,
                    transparency = danmakuTransparency,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Tap area
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        showControls = !showControls
                        controlsTimeoutJob?.cancel()
                        if (showControls) {
                            controlsTimeoutJob = coroutineScope.launch {
                                delay(CONTROLS_TIMEOUT_MS)
                                showControls = false
                            }
                        }
                    }
            )

            // Center play button
            AnimatedVisibility(
                visible = showControls,
                enter = fadeIn() + scaleIn(initialScale = 0.8f),
                exit = fadeOut() + scaleOut(targetScale = 0.8f),
                modifier = Modifier.align(Alignment.Center)
            ) {
                IconButton(
                    onClick = {
                        exoPlayer?.let { player ->
                            player.playWhenReady = !isPlaying
                        }
                    },
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            // Back button (top left)
            if (showControls) {
                IconButton(
                    onClick = { handleBack() },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(16.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "返回",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Right side buttons
            if (showControls) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp, top = 80.dp, bottom = 80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    RightSideButton(
                        icon = if (isDanmakuVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        label = if (isDanmakuVisible) "弹幕" else "关",
                        onClick = { viewModel.toggleDanmakuVisibility() }
                    )

                    RightSideButton(
                        icon = Icons.Filled.Edit,
                        label = "发弹幕",
                        onClick = {
                            showDanmakuInput = true
                            showControls = false
                        }
                    )

                    RightSideButton(
                        icon = Icons.Filled.Speed,
                        label = "${playbackSpeed}x",
                        onClick = { showSpeedDialog = true }
                    )

                    RightSideButton(
                        icon = Icons.Filled.ChatBubbleOutline,
                        label = if (commentCount > 0) "$commentCount" else "评论",
                        onClick = { viewModel.toggleComments() }
                    )

                    RightSideButton(
                        icon = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        label = if (likeCount > 0) "$likeCount" else "点赞",
                        onClick = {
                            if (!isLoadingLike) {
                                viewModel.toggleLike(videoId, currentUserId)
                            }
                        },
                        iconTint = if (isLiked) Color.Red else Color.White
                    )

                    RightSideButton(
                        icon = Icons.Filled.MoreVert,
                        label = "更多",
                        onClick = { viewModel.toggleDanmakuControl() }
                    )
                }
            }

            // Bottom info and danmaku input
            if (showControls && !showDanmakuInput) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(0.65f)
                        .padding(start = 12.dp, bottom = 80.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = videoTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 14.sp
                        )
                        if (isPlaying) {
                            Text(
                                text = "播放中",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Danmaku input bar at bottom
            if (showDanmakuInput) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = danmakuInputText,
                            onValueChange = { danmakuInputText = it },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            placeholder = {
                                Text(
                                    text = "发送弹幕...",
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 14.sp
                                )
                            },
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 14.sp
                            ),
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                focusedBorderColor = AppleBlue,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                cursorColor = AppleBlue
                            ),
                            singleLine = true,
                            maxLines = 1
                        )
                        IconButton(
                            onClick = {
                                if (danmakuInputText.isNotEmpty() && currentUserId != null) {
                                    // Send danmaku with current playback timestamp
                                    viewModel.sendDanmaku(
                                        videoId = videoId,
                                        userId = currentUserId!!,
                                        content = danmakuInputText,
                                        timestamp = currentPlaybackPosition
                                    )
                                    danmakuInputText = ""
                                    showDanmakuInput = false
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(AppleBlue)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Send,
                                contentDescription = "发送",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                showDanmakuInput = false
                            },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBack,
                                contentDescription = "关闭",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Speed dialog
            if (showSpeedDialog) {
                SpeedDialog(
                    currentSpeed = playbackSpeed,
                    onSpeedSelected = { speed ->
                        playbackSpeed = speed
                        exoPlayer?.setPlaybackSpeed(speed)
                        showSpeedDialog = false
                    },
                    onDismiss = { showSpeedDialog = false }
                )
            }

            // Danmaku settings
            if (showDanmakuControl) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable { viewModel.toggleDanmakuControl() },
                    contentAlignment = Alignment.Center
                ) {
                    com.example.dramaapp.ui.components.DanmakuControlExpanded(
                        isVisible = isDanmakuVisible,
                        onVisibilityChange = { viewModel.toggleDanmakuVisibility() },
                        fontSize = danmakuSize,
                        onFontSizeChange = viewModel::setDanmakuSize,
                        transparency = danmakuTransparency,
                        onTransparencyChange = viewModel::setDanmakuTransparency,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }

            // Comment sheet
            CommentSheet(
                comments = comments,
                commentCount = commentCount,
                isVisible = showComments,
                onDismiss = { viewModel.toggleComments() },
                onCommentSubmit = { content, parentId, replyToUserName ->
                    viewModel.sendComment(
                        videoId = videoId,
                        userId = currentUserId,
                        userName = currentUsername ?: "用户",
                        avatarUrl = currentAvatarUrl,
                        content = content,
                        parentId = parentId,
                        replyToUserName = replyToUserName
                    )
                }
            )
        }
    }
}

@Composable
private fun RightSideButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    iconTint: Color = Color.White
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }
        if (label.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SpeedDialog(
    currentSpeed: Float,
    onSpeedSelected: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "播放速度",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(16.dp))
                speeds.forEach { speed ->
                    Text(
                        text = "${speed}x",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (speed == currentSpeed) AppleBlue else Color.DarkGray,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSpeedSelected(speed) }
                            .padding(vertical = 12.dp)
                    )
                }
            }
        }
    }
}