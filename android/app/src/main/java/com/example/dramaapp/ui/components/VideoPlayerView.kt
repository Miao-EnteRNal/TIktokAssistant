package com.example.dramaapp.ui.components

import android.view.ViewGroup
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.ui.PlayerView

@Composable
fun VideoPlayerView(
    videoUrl: String,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = true,
    startPosition: Long = 0,
    onPlayerReady: (ExoPlayer) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // ExoPlayer instance - created once and preserved across recompositions
    var exoPlayer by remember { mutableStateOf<ExoPlayer?>(null) }

    // Combined lifecycle management - create player and handle lifecycle in one effect
    DisposableEffect(videoUrl, lifecycleOwner) {
        // Create player
        val player = ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri(videoUrl)
            setMediaItem(mediaItem)
            prepare()
            if (startPosition > 0) {
                seekTo(startPosition)
            }
            onPlayerReady(this)
        }
        exoPlayer = player

        // Auto-play if enabled
        if (autoPlay) {
            player.playWhenReady = true
        }

        // Lifecycle observer for pause/resume
        val observer = LifecycleEventObserver { _, event ->
            try {
                when (event) {
                    Lifecycle.Event.ON_STOP -> {
                        player.playWhenReady = false
                    }
                    Lifecycle.Event.ON_START -> {
                        if (autoPlay) {
                            player.playWhenReady = true
                        }
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            // Remove observer first, then cleanup
            lifecycleOwner.lifecycle.removeObserver(observer)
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

    // Only render AndroidView if player exists
    exoPlayer?.let { player ->
        AndroidView(
            modifier = modifier,
            factory = { ctx ->
                PlayerView(ctx).apply {
                    this.player = player
                    useController = true
                    controllerAutoShow = true
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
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
}