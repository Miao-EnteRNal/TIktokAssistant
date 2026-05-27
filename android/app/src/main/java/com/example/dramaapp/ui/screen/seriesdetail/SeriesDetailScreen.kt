package com.example.dramaapp.ui.screen.seriesdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
                ) {
                    // 顶部大封面
                    AsyncImage(
                        model = series?.coverUrl,
                        contentDescription = series?.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(16.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )

                    // 短剧信息
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = series?.title ?: "",
                            style = MaterialTheme.typography.titleLarge,
                            color = AppleTextPrimary
                        )
                        series?.totalEpisodes?.let { episodes ->
                            Text(
                                text = "共${episodes}集",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppleTextSecondary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        series?.description?.let { desc ->
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppleTextSecondary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }

                    // 选集标题
                    Text(
                        text = "选集播放",
                        style = MaterialTheme.typography.titleMedium,
                        color = AppleTextPrimary,
                        modifier = Modifier.padding(16.dp)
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
        border = androidx.compose.foundation.BorderStroke(1.dp, AppleTextSecondary.copy(alpha = 0.3f))
    ) {
        Text(text = "${episode}", fontSize = 18.sp)
    }
}