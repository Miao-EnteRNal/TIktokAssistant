package com.example.dramaapp.player

import android.content.Context
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object ExoPlayerManager {

    private var player: ExoPlayer? = null
    private var positionCallback: ((Long) -> Unit)? = null
    private val playerScope = CoroutineScope(Dispatchers.Main)
    private var positionUpdateJob: kotlinx.coroutines.Job? = null

    fun initializePlayer(context: Context): ExoPlayer {
        if (player == null) {
            player = ExoPlayer.Builder(context).build().apply {
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        // Handle playback state changes
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        if (isPlaying) {
                            startPositionUpdates()
                        } else {
                            stopPositionUpdates()
                        }
                    }

                    override fun onPositionDiscontinuity(reason: Int) {
                        // Handle position discontinuity (seek, etc.)
                    }
                })
            }
        }
        return player!!
    }

    fun prepareMediaSource(videoUrl: String) {
        player?.let { exoPlayer ->
            val mediaItem = MediaItem.fromUri(videoUrl)
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
        }
    }

    fun play() {
        player?.playWhenReady = true
    }

    fun pause() {
        player?.playWhenReady = false
    }

    fun seekTo(positionMs: Long) {
        player?.seekTo(positionMs)
    }

    fun release() {
        stopPositionUpdates()
        player?.release()
        player = null
        positionCallback = null
    }

    fun setPositionCallback(callback: (Long) -> Unit) {
        positionCallback = callback
    }

    private fun startPositionUpdates() {
        stopPositionUpdates()
        positionUpdateJob = playerScope.launch {
            while (player?.isPlaying == true) {
                val position = player?.currentPosition ?: 0L
                positionCallback?.invoke(position)
                delay(1000) // Update every second
            }
        }
    }

    private fun stopPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = null
    }

    fun getPlayer(): ExoPlayer? = player
}