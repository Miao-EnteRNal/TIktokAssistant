package com.example.dramaapp.ui.screen.player.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.dramaapp.domain.model.Highlight
import kotlinx.coroutines.delay

@Composable
fun HighlightOverlay(
    highlight: Highlight?,
    onInteraction: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showHearts by remember { mutableStateOf(false) }

    AnimatedVisibility(
        visible = highlight != null,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
        modifier = modifier
    ) {
        highlight?.let { currentHighlight ->
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = currentHighlight.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = currentHighlight.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                maxLines = 2
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        InteractionButton(
                            onClick = {
                                onInteraction()
                                showHearts = true
                            }
                        )
                    }
                }

                if (showHearts) {
                    FloatingHeartAnimation(
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )

                    LaunchedEffect(showHearts) {
                        delay(2000)
                        showHearts = false
                    }
                }
            }
        }
    }
}

@Composable
fun InteractionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isClicked by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isClicked) 1.3f else 1f,
        animationSpec = tween(durationMillis = 200),
        finishedListener = {
            if (isClicked) {
                isClicked = false
            }
        },
        label = "heart_scale"
    )

    IconButton(
        onClick = {
            isClicked = true
            onClick()
        },
        modifier = modifier.scale(scale)
    ) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = "点赞",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
fun FloatingHeartAnimation(
    modifier: Modifier = Modifier
) {
    val particles = remember { List(5) { it } }

    Box(
        modifier = modifier.height(200.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        particles.forEach { index ->
            HeartParticle(
                delay = index * 100L,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun HeartParticle(
    delay: Long,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    var offsetY by remember { mutableStateOf(0f) }

    LaunchedEffect(delay) {
        delay(delay)
        visible = true
        repeat(20) {
            offsetY = it * 10f
            delay(50)
        }
        visible = false
        offsetY = 0f
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer { translationY = -offsetY }
        )
    }
}
