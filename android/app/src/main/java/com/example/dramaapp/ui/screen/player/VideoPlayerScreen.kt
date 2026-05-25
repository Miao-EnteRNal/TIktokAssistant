package com.example.dramaapp.ui.screen.player

import android.view.ViewGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.dramaapp.player.ExoPlayerManager
import com.example.dramaapp.ui.screen.player.components.BranchInputBottomSheet
import com.example.dramaapp.ui.screen.player.components.BranchSelector
import com.example.dramaapp.ui.screen.player.components.GeneratedContentView
import com.example.dramaapp.ui.screen.player.components.HighlightOverlay
import com.example.dramaapp.ui.screen.player.components.InteractionStatsView
import com.google.android.exoplayer2.ui.PlayerView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(
    videoId: Long,
    viewModel: VideoPlayerViewModel = hiltViewModel(),
    interactionViewModel: InteractionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val interactionStats by interactionViewModel.interactionStats.collectAsState()
    val generatedContent by viewModel.generatedContent.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    var showInputSheet by remember { mutableStateOf(false) }

    LaunchedEffect(videoId) {
        viewModel.loadVideo(videoId)
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            // Handle events
        }
    }

    LaunchedEffect(Unit) {
        interactionViewModel.uiEvent.collect { event ->
            // Handle events
        }
    }

    // Connect SSE when video loads, disconnect when leaving
    LaunchedEffect(uiState.video) {
        uiState.video?.let {
            interactionViewModel.connectSse(videoId)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            interactionViewModel.disconnectSse()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.video?.title ?: "Loading...") }
            )
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator()
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .padding(horizontal = 16.dp)
                        )
                    }
                }
            }
            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = uiState.error!!,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = { viewModel.retry(videoId) }) {
                            Text("Retry")
                        }
                    }
                }
            }
            uiState.video != null -> {
                val context = LocalContext.current
                val videoUrl = uiState.video?.videoUrl

                val exoPlayer = remember { ExoPlayerManager.initializePlayer(context) }

                DisposableEffect(Unit) {
                    ExoPlayerManager.setPositionCallback { positionMs ->
                        viewModel.onPlaybackPositionChanged(positionMs)
                    }

                    videoUrl?.let { ExoPlayerManager.prepareMediaSource(it) }
                    ExoPlayerManager.play()

                    onDispose {
                        ExoPlayerManager.release()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    // ExoPlayer view
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = exoPlayer
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                useController = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .align(Alignment.TopCenter)
                    )

                    // Player controls overlay
                    PlayerControls(
                        isPlaying = uiState.isPlaying,
                        onPlayClick = { ExoPlayerManager.play() },
                        onPauseClick = { ExoPlayerManager.pause() },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )

                    // Highlight overlay with interaction stats
                    uiState.currentHighlight?.let { highlight ->
                        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                            HighlightOverlay(
                                highlight = highlight,
                                onInteraction = {
                                    interactionViewModel.createInteraction(
                                        highlightId = highlight.id,
                                        userId = 1L, // TODO: Get from user session
                                        type = highlight.interactionType,
                                        content = null
                                    )
                                }
                            )

                            // Display interaction stats for current highlight
                            InteractionStatsView(
                                highlightId = highlight.id,
                                stats = interactionStats,
                                modifier = Modifier.align(Alignment.BottomEnd)
                            )
                        }
                    }
                }

                // Show BranchSelector when a branch is triggered
                uiState.currentBranch?.let { branch ->
                    BranchSelector(
                        branch = branch,
                        onOptionSelected = { optionId ->
                            viewModel.clearCurrentBranch()
                            // Handle branch selection logic
                        },
                        onDismiss = {
                            viewModel.clearCurrentBranch()
                        },
                        onCustomInputRequested = {
                            showInputSheet = true
                        }
                    )
                }

                // Show BranchInputBottomSheet for custom prompt input
                if (showInputSheet) {
                    BranchInputBottomSheet(
                        onDismiss = { showInputSheet = false },
                        onGenerate = { prompt ->
                            val context = uiState.video?.title ?: ""
                            val branchId = uiState.currentBranch?.id ?: 0L
                            viewModel.generateBranchContent(prompt, context, branchId)
                            showInputSheet = false
                        },
                        isGenerating = isGenerating
                    )
                }

                // Show GeneratedContentView when content is available
                generatedContent?.let { content ->
                    GeneratedContentView(
                        generatedContent = content,
                        onDismiss = { viewModel.clearGeneratedContent() }
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerControls(
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = { if (isPlaying) onPauseClick() else onPlayClick() }
        ) {
            Text(if (isPlaying) "Pause" else "Play")
        }
    }
}
