package com.example.dramaapp.ui.screen.player.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.dramaapp.domain.model.InteractionStats

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun InteractionStatsView(
    highlightId: Long,
    stats: Map<Long, InteractionStats>,
    modifier: Modifier = Modifier
) {
    val currentStats = stats[highlightId]

    if (currentStats != null) {
        Row(
            modifier = modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Like count with animated number
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Likes",
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(4.dp))
            AnimatedContent(
                targetState = currentStats.count,
                label = "LikeCountAnimation"
            ) { count ->
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Emoji/interaction type count
            Icon(
                imageVector = Icons.Default.ThumbUp,
                contentDescription = currentStats.interactionType,
                tint = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.width(4.dp))
            AnimatedContent(
                targetState = currentStats.count,
                label = "EmojiCountAnimation"
            ) { count ->
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}