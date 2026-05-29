package com.example.dramaapp.ui.screen.videodetail

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.dramaapp.ui.components.VideoPlayerView
import com.example.dramaapp.ui.components.CommentSheet
import com.example.dramaapp.ui.navigation.navigateToFullPlayer
import com.example.dramaapp.ui.theme.*
import com.google.android.exoplayer2.ExoPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoDetailScreen(
    navController: NavController,
    videoId: Long,
    seriesId: Long,
    viewModel: VideoDetailViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val video by viewModel.video.collectAsState()
    val videos by viewModel.videos.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val comments by viewModel.comments.collectAsState()
    val commentCount by viewModel.commentCount.collectAsState()
    val showComments by viewModel.showComments.collectAsState()
    val commentError by viewModel.commentError.collectAsState()

    // 当前用户信息
    val currentUserId by viewModel.currentUserId.collectAsState()
    val currentUsername by viewModel.currentUsername.collectAsState()
    val currentAvatarUrl by viewModel.currentAvatarUrl.collectAsState()

    var isExiting by remember { mutableStateOf(false) }
    var currentPlayerPosition by remember { mutableStateOf(0L) }
    var exoPlayerRef by remember { mutableStateOf<ExoPlayer?>(null) }
    var isNavigatingToFullscreen by remember { mutableStateOf(false) }

    // 显示错误Toast
    LaunchedEffect(commentError) {
        commentError?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            viewModel.clearCommentError()
        }
    }

    LaunchedEffect(videoId) {
        viewModel.loadVideo(videoId)
    }

    // Track playback position periodically
    LaunchedEffect(exoPlayerRef) {
        if (exoPlayerRef != null) {
            while (true) {
                kotlinx.coroutines.delay(1000)
                currentPlayerPosition = exoPlayerRef?.currentPosition ?: 0
            }
        }
    }

    fun handleBack() {
        isExiting = true
        navController.popBackStack()
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = video?.title ?: "视频播放",
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { handleBack() }) {
                        Icon(Icons.Filled.ArrowBack, "返回", tint = Color.White)
                    }
                },
                actions = {
                    video?.let { v ->
                        IconButton(onClick = {
                            // 先暂停当前播放器并获取位置
                            exoPlayerRef?.let { player ->
                                player.playWhenReady = false
                                currentPlayerPosition = player.currentPosition
                            }
                            isNavigatingToFullscreen = true
                            navigateToFullPlayer(
                                navController,
                                v.id,
                                v.title ?: "视频播放",
                                v.videoUrl,
                                currentPlayerPosition
                            )
                        }) {
                            Icon(Icons.Filled.Fullscreen, "全屏", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        }
    ) { paddingValues ->
        if (isExiting) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black))
            return@Scaffold
        }

        when (uiState) {
            is VideoDetailViewModel.UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppleBlue)
                }
            }
            is VideoDetailViewModel.UiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                        .padding(paddingValues)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(Color.Black)
                    ) {
                        video?.videoUrl?.let { url ->
                            VideoPlayerView(
                                videoUrl = url,
                                modifier = Modifier.fillMaxSize(),
                                autoPlay = true,
                                onPlayerReady = { player ->
                                    exoPlayerRef = player
                                }
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = video?.title ?: "",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AppleTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    video?.episode?.let { ep ->
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Filled.PlayCircleOutline, null, tint = AppleBlue, modifier = Modifier.size(18.dp))
                                            Text("第${ep}集", style = MaterialTheme.typography.bodyMedium, color = AppleBlue, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    video?.duration?.let { duration ->
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Filled.Schedule, null, tint = AppleTextSecondary, modifier = Modifier.size(16.dp))
                                            Text(formatDuration(duration), style = MaterialTheme.typography.bodyMedium, color = AppleTextSecondary)
                                        }
                                    }
                                }

                                Divider(color = AppleDivider)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                                ) {
                                    ActionButton(Icons.Filled.FavoriteBorder, "点赞", {})
                                    ActionButton(Icons.Filled.StarBorder, "收藏", {})
                                    ActionButton(Icons.Filled.Share, "分享", {})
                                }
                            }
                        }

                        // 选集列表
                        if (videos.isNotEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("选集", style = MaterialTheme.typography.titleMedium, color = AppleTextPrimary, fontWeight = FontWeight.Bold)
                                        Text("共${videos.size}集", style = MaterialTheme.typography.bodySmall, color = AppleTextSecondary)
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        videos.forEach { v ->
                                            EpisodeChip(
                                                episode = v.episode ?: 1,
                                                isSelected = v.id == video?.id,
                                                onClick = { viewModel.switchToEpisode(v.episode ?: 1) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 评论区
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("评论", style = MaterialTheme.typography.titleMedium, color = AppleTextPrimary, fontWeight = FontWeight.Bold)
                                    Text("($commentCount)", style = MaterialTheme.typography.bodyMedium, color = AppleTextSecondary)
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = {
                                        android.util.Log.d("VideoDetailScreen", "评论按钮点击")
                                        Toast.makeText(context, "正在加载评论...", Toast.LENGTH_SHORT).show()
                                        viewModel.toggleComments()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = AppleBlue),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("查看并发送评论")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

                // 评论弹窗
                CommentSheet(
                    comments = comments,
                    commentCount = commentCount,
                    isVisible = showComments,
                    onDismiss = { viewModel.toggleComments() },
                    onCommentSubmit = { content, parentId, replyToUserName ->
                        video?.id?.let { vId ->
                            viewModel.sendComment(
                                videoId = vId,
                                userId = currentUserId,
                                userName = currentUsername ?: "用户",
                                avatarUrl = currentAvatarUrl,
                                content = content,
                                parentId = parentId,
                                replyToUserName = replyToUserName
                            )
                        }
                    }
                )
            }
            is VideoDetailViewModel.UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.ErrorOutline, "错误", tint = AppleRed, modifier = Modifier.size(64.dp))
                        Text((uiState as VideoDetailViewModel.UiState.Error).message, color = AppleTextPrimary)
                        Button(onClick = { viewModel.loadVideo(videoId) }, colors = ButtonDefaults.buttonColors(containerColor = AppleBlue)) {
                            Text("重试")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Icon(icon, null, tint = AppleTextSecondary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = AppleTextSecondary)
    }
}

@Composable
private fun EpisodeChip(episode: Int, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) AppleBlue else AppleDivider,
        onClick = onClick
    ) {
        Text(
            text = "第${episode}集",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isSelected) Color.White else AppleTextPrimary,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun formatDuration(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return when {
        hours > 0 -> "${hours}:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
        minutes > 0 -> "${minutes}:${secs.toString().padStart(2, '0')}"
        else -> "${secs}秒"
    }
}