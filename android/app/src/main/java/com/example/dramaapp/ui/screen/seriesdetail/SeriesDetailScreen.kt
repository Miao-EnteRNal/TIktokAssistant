package com.example.dramaapp.ui.screen.seriesdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.dramaapp.ui.navigation.navigateToVideoDetail
import com.example.dramaapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SeriesDetailScreen(
    navController: NavController,
    seriesId: Long,
    viewModel: SeriesDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val series by viewModel.series.collectAsState()

    LaunchedEffect(seriesId) {
        viewModel.loadSeriesDetail(seriesId)
    }

    Scaffold(
        containerColor = AppleBackground,
        topBar = {
            TopAppBar(
                title = { Text(series?.title ?: "短剧详情") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppleCardBackground)
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is SeriesDetailViewModel.UiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppleBlue)
                }
            }
            is SeriesDetailViewModel.UiState.Success -> {
                val videos = state.videos

                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                ) {
                    // 封面和简介区域（左右布局）
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 左侧封面（和主页卡片相同比例）
                        AsyncImage(
                            model = series?.coverUrl,
                            contentDescription = series?.title,
                            modifier = Modifier
                                .width(160.dp)
                                .height(240.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )

                        // 右侧简介信息
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // 短剧标题
                            Text(
                                text = series?.title ?: "",
                                style = MaterialTheme.typography.titleLarge,
                                color = AppleTextPrimary,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                            )

                            // 总集数
                            series?.totalEpisodes?.let { episodes ->
                                Text(
                                    text = "共${episodes}集",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AppleTextSecondary
                                )
                            }

                            // 状态
                            series?.status?.let { status ->
                                Text(
                                    text = when (status) {
                                        "ongoing" -> "连载中"
                                        "completed" -> "已完结"
                                        else -> status
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (status == "ongoing") AppleBlue else AppleTextSecondary
                                )
                            }

                            // 简介
                            series?.description?.let { desc ->
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AppleTextSecondary,
                                    maxLines = 8,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            } ?: run {
                                // 如果没有简介，显示默认提示
                                Text(
                                    text = "暂无简介",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AppleTextSecondary.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }

                    // 选集标题
                    Text(
                        text = "选集播放",
                        style = MaterialTheme.typography.titleMedium,
                        color = AppleTextPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    // 集数按钮网格
                    androidx.compose.foundation.layout.FlowRow(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        videos.sortedBy { it.episode }.forEach { video ->
                            EpisodeButton(
                                episode = video.episode,
                                onClick = { navigateToVideoDetail(navController, video.id, seriesId) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
            is SeriesDetailViewModel.UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(state.message, style = MaterialTheme.typography.bodyLarge, color = AppleRed)
                        Button(onClick = { viewModel.loadSeriesDetail(seriesId) }, colors = ButtonDefaults.buttonColors(containerColor = AppleBlue)) {
                            Text("重试")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodeButton(
    episode: Int,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.size(64.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = AppleTextPrimary
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, AppleTextSecondary.copy(alpha = 0.3f)),
        contentPadding = PaddingValues(0.dp)  // 移除默认padding，确保居中
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${episode}",
                fontSize = 18.sp,
                maxLines = 1
            )
        }
    }
}