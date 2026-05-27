package com.example.dramaapp.ui.screen.videodetail

import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import com.example.dramaapp.ui.navigation.navigateToFullPlayer
import com.example.dramaapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoDetailScreen(
    navController: NavController,
    videoId: Long,
    seriesId: Long,
    viewModel: VideoDetailViewModel = hiltViewModel()
) {
    val video by viewModel.video.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    var exoPlayer by remember { mutableStateOf<ExoPlayer?>(null) }

    LaunchedEffect(videoId) {
        viewModel.loadVideo(videoId)
    }

    LaunchedEffect(video?.videoUrl) {
        video?.videoUrl?.let { url ->
            // 初始化ExoPlayer
            // Note: 实际项目中应该通过DI提供ExoPlayer实例
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer?.release()
        }
    }

    Scaffold(
        containerColor = AppleBackground,
        topBar = {
            TopAppBar(
                title = { Text(video?.title ?: "视频详情") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppleCardBackground)
            )
        }
    ) { paddingValues ->
        when (uiState) {
            is VideoDetailViewModel.UiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppleBlue)
                }
            }
            is VideoDetailViewModel.UiState.Success -> {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                ) {
                    // 半屏播放器
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .padding(8.dp)
                    ) {
                        // 播放器视图占位
                        // 实际项目中使用AndroidView包装ExoPlayer
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("播放器区域", color = AppleTextSecondary)
                        }

                        // 全屏按钮
                        IconButton(
                            onClick = { navigateToFullPlayer(navController, videoId) },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(Icons.Filled.Fullscreen, "全屏播放", tint = AppleBlue)
                        }
                    }

                    // 短剧信息卡片
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AppleCardBackground),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                text = video?.title ?: "",
                                style = MaterialTheme.typography.titleMedium,
                                color = AppleTextPrimary
                            )
                            video?.episode?.let { ep ->
                                Text(
                                    text = "第${ep}集",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AppleTextSecondary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            video?.duration?.let { duration ->
                                Text(
                                    text = "时长: ${duration}秒",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AppleTextSecondary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }

                    // 评论区占位 - CommentSheet需要完整的评论数据
                    // 实际项目中应该在这里集成完整的评论功能
                    Text(
                        text = "评论区",
                        style = MaterialTheme.typography.titleMedium,
                        color = AppleTextPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                    Text(
                        text = "评论功能待集成",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppleTextSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
            is VideoDetailViewModel.UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text((uiState as VideoDetailViewModel.UiState.Error).message, style = MaterialTheme.typography.bodyLarge, color = AppleRed)
                        Button(onClick = { viewModel.loadVideo(videoId) }, colors = ButtonDefaults.buttonColors(containerColor = AppleBlue)) {
                            Text("重试")
                        }
                    }
                }
            }
        }
    }
}