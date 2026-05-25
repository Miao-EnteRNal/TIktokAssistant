package com.example.dramaapp.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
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
import com.example.dramaapp.ui.theme.AppleTextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

data class DanmakuRenderState(
    val danmaku: Danmaku,
    val startX: Float,
    val endX: Float,
    val y: Float,
    var progress: Float = 0f,
    val isActive: Boolean = true,
    val speed: Float // Progress per millisecond
)

private const val DANMAKU_ANIMATION_DURATION_MS = 8000L
private const val DANMAKU_UPDATE_INTERVAL_MS = 16L // ~60fps
private const val DANMAKU_MAX_ROWS = 12
private const val DANMAKU_ROW_HEIGHT = 40f

@Composable
fun DanmakuOverlay(
    danmakuList: List<Danmaku>,
    isVisible: Boolean,
    fontSize: DanmakuSize = DanmakuSize.MEDIUM,
    transparency: Float = 1f,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }

    val textMeasurer = rememberTextMeasurer()

    // Track active danmaku positions
    val activeDanmakuStates = remember { mutableStateListOf<DanmakuRenderState>() }

    // Animation frame driver
    var animationFrame by remember { mutableFloatStateOf(0f) }

    // Add new danmaku to render queue
    LaunchedEffect(danmakuList) {
        danmakuList.forEach { danmaku ->
            val yPosition = if (danmaku.positionY > 0) {
                danmaku.positionY
            } else {
                // Auto-assign row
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

    // Animation loop
    LaunchedEffect(isVisible) {
        while (isActive && isVisible) {
            delay(DANMAKU_UPDATE_INTERVAL_MS)
            // Update progress for all active danmaku
            activeDanmakuStates.forEachIndexed { index, state ->
                if (state.isActive) {
                    state.progress += state.speed * DANMAKU_UPDATE_INTERVAL_MS
                    if (state.progress >= 1f) {
                        state.isActive = false
                    }
                }
            }
            // Remove completed danmaku
            activeDanmakuStates.removeAll { !it.isActive }
            // Trigger recomposition
            animationFrame += 1f
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (!isVisible) return

        activeDanmakuStates.forEach { state ->
            if (!state.isActive) return@forEach

            // Calculate current position based on progress
            val currentX = state.startX + (state.endX - state.startX) * state.progress

            // Parse color from danmaku
            val textColor = try {
                Color(android.graphics.Color.parseColor(state.danmaku.color))
            } catch (e: Exception) {
                AppleTextPrimary
            }.copy(alpha = transparency)

            // Calculate font size based on danmaku's size
            val danmakuFontSize = state.danmaku.fontSize.toFontSizeSp()

            val textStyle = TextStyle(
                color = textColor,
                fontSize = danmakuFontSize.sp
            )

            // Draw text shadow for better visibility
            drawIntoCanvas { canvas ->
                canvas.nativeCanvas.drawText(
                    state.danmaku.content,
                    currentX,
                    state.y,
                    Paint().asFrameworkPaint().apply {
                        color = Color.Black.copy(alpha = 0.5f * transparency).toArgb()
                        textSize = with(density) { danmakuFontSize.sp.toPx() }
                        setShadowLayer(4f, 2f, 2f, Color.Black.copy(alpha = 0.5f).toArgb())
                    }
                )
            }

            // Draw main text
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
