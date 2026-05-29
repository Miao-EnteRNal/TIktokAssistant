package com.example.dramaapp.ui.components

import android.graphics.Paint as AndroidPaint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dramaapp.domain.model.Danmaku
import com.example.dramaapp.domain.model.DanmakuSize
import com.example.dramaapp.domain.model.toFontSizeSp
import com.example.dramaapp.ui.theme.AppleTextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

data class DanmakuRenderState(
    val danmaku: Danmaku,
    val startX: Float,
    val endX: Float,
    val y: Float,
    var progress: Float = 0f,
    var isActive: Boolean = true,
    val speed: Float
)

private const val DANMAKU_ANIMATION_DURATION_MS = 8000L
private const val DANMAKU_UPDATE_INTERVAL_MS = 16L
private const val DANMAKU_MAX_ROWS = 12
private const val DANMAKU_ROW_HEIGHT = 40f
private const val DANMAKU_TIME_WINDOW_MS = 500L // Show danmaku within 500ms of timestamp

@Composable
fun DanmakuOverlay(
    danmakuList: List<Danmaku>,
    isVisible: Boolean,
    currentPlaybackPosition: Long = 0, // in milliseconds
    fontSize: DanmakuSize = DanmakuSize.MEDIUM,
    transparency: Float = 1f,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }

    val textMeasurer = rememberTextMeasurer()

    val activeDanmakuStates = remember { mutableStateListOf<DanmakuRenderState>() }
    // Track which danmaku have been shown (by ID)
    val shownDanmakuIds = remember { mutableStateListOf<Long>() }

    var animationFrame by remember { mutableFloatStateOf(0f) }

    // Add danmaku to render queue when playback position matches timestamp
    LaunchedEffect(currentPlaybackPosition) {
        if (!isVisible) return@LaunchedEffect

        // Find danmaku that should be shown at current position
        danmakuList.forEach { danmaku ->
            // Skip if already shown
            if (shownDanmakuIds.contains(danmaku.id)) return@forEach

            // Check if current playback position is within window of danmaku timestamp
            val danmakuTimestamp = danmaku.timestamp
            val isWithinWindow = currentPlaybackPosition >= danmakuTimestamp &&
                currentPlaybackPosition < danmakuTimestamp + DANMAKU_TIME_WINDOW_MS

            if (isWithinWindow) {
                shownDanmakuIds.add(danmaku.id)

                val yPosition = if (danmaku.positionY > 0) {
                    danmaku.positionY
                } else {
                    val usedRows = activeDanmakuStates
                        .filter { it.isActive && it.progress < 0.3f }
                        .map { it.y }
                    var targetRow = (0 until DANMAKU_MAX_ROWS).random()
                    for (i in 0 until DANMAKU_MAX_ROWS) {
                        val testRow = (targetRow + i) % DANMAKU_MAX_ROWS
                        if (usedRows.none { kotlin.math.abs(it - testRow * DANMAKU_ROW_HEIGHT) < DANMAKU_ROW_HEIGHT * 0.5f }) {
                            targetRow = testRow
                            break
                        }
                    }
                    targetRow * DANMAKU_ROW_HEIGHT + 20f
                }

                val startX = screenWidthPx + 100f
                val endX = -with(density) { 200.dp.toPx() }

                activeDanmakuStates.add(
                    DanmakuRenderState(
                        danmaku = danmaku,
                        startX = startX,
                        endX = endX,
                        y = yPosition,
                        speed = 1f / DANMAKU_ANIMATION_DURATION_MS
                    )
                )
            }
        }
    }

    // Clear shown danmaku when playback position resets (e.g., video restarts)
    LaunchedEffect(danmakuList) {
        // Reset when danmaku list changes (new video)
        shownDanmakuIds.clear()
        activeDanmakuStates.clear()
    }

    // Animation loop
    LaunchedEffect(isVisible) {
        while (isActive && isVisible) {
            delay(DANMAKU_UPDATE_INTERVAL_MS)
            activeDanmakuStates.forEachIndexed { index, state ->
                if (state.isActive) {
                    state.progress += state.speed * DANMAKU_UPDATE_INTERVAL_MS
                    if (state.progress >= 1f) {
                        state.isActive = false
                    }
                }
            }
            activeDanmakuStates.removeAll { !it.isActive }
            animationFrame += 1f
        }
    }

    if (isVisible) {
        Canvas(modifier = modifier.fillMaxSize()) {
            activeDanmakuStates.forEach { state ->
                if (!state.isActive) return@forEach

                val currentX = state.startX + (state.endX - state.startX) * state.progress

                val textColor = try {
                    Color(android.graphics.Color.parseColor(state.danmaku.color))
                } catch (e: Exception) {
                    AppleTextPrimary
                }.copy(alpha = transparency)

                val danmakuFontSize = state.danmaku.fontSize.toFontSizeSp()

                val textStyle = TextStyle(
                    color = textColor,
                    fontSize = danmakuFontSize.sp,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.5f * transparency),
                        offset = Offset(2f, 2f),
                        blurRadius = 4f
                    )
                )

                val measuredText = textMeasurer.measure(
                    text = state.danmaku.content,
                    style = textStyle
                )

                drawText(
                    textMeasurer = textMeasurer,
                    text = state.danmaku.content,
                    style = textStyle,
                    topLeft = Offset(currentX, state.y - measuredText.size.height / 2)
                )
            }
        }
    }
}