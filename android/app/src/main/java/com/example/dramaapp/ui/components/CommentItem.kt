package com.example.dramaapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dramaapp.domain.model.Comment
import com.example.dramaapp.domain.model.CommentReply
import com.example.dramaapp.ui.theme.AppleBackground
import com.example.dramaapp.ui.theme.AppleBlue
import com.example.dramaapp.ui.theme.AppleCardBackground
import com.example.dramaapp.ui.theme.AppleDivider
import com.example.dramaapp.ui.theme.AppleRed
import com.example.dramaapp.ui.theme.AppleTextPrimary
import com.example.dramaapp.ui.theme.AppleTextSecondary

@Composable
fun CommentItem(
    comment: Comment,
    onLikeClick: () -> Unit,
    onReplyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Main comment
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Avatar
            CommentAvatar(
                avatarUrl = comment.avatarUrl,
                username = comment.username
            )

            // Content column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Username
                Text(
                    text = comment.username,
                    style = MaterialTheme.typography.titleSmall,
                    color = AppleTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Comment content
                Text(
                    text = comment.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppleTextPrimary,
                    maxLines = 10,
                    overflow = TextOverflow.Ellipsis
                )

                // Action row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Timestamp
                    Text(
                        text = formatCommentTime(comment.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = AppleTextSecondary
                    )

                    // Like button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = onLikeClick,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (comment.isLiked) Icons.Filled.Favorite
                                              else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (comment.isLiked) AppleRed else AppleTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = formatLikeCount(comment.likeCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (comment.isLiked) AppleRed else AppleTextSecondary
                        )
                    }

                    // Reply button
                    TextButton(
                        text = "回复",
                        onClick = onReplyClick
                    )
                }
            }
        }

        // Nested replies
        if (comment.replies.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp)
                    .background(
                        color = AppleBackground,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                comment.replies.forEach { reply ->
                    CommentReplyItem(
                        reply = reply,
                        onLikeClick = { /* Reply like logic */ },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Show more replies button if applicable
                if (comment.replies.size >= 3) {
                    TextButton(
                        text = "查看更多回复",
                        onClick = { /* Show more replies */ },
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // Divider
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .padding(start = 52.dp)
                .background(AppleDivider)
        )
    }
}

@Composable
fun CommentReplyItem(
    reply: CommentReply,
    onLikeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Avatar (smaller)
        CommentAvatar(
            avatarUrl = reply.avatarUrl,
            username = reply.username,
            size = 24.dp
        )

        // Content
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = reply.username,
                style = MaterialTheme.typography.labelMedium,
                color = AppleBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = reply.content,
                style = MaterialTheme.typography.bodySmall,
                color = AppleTextPrimary,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = formatCommentTime(reply.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = AppleTextSecondary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = if (reply.isLiked) Icons.Filled.Favorite
                                      else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (reply.isLiked) AppleRed else AppleTextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = formatLikeCount(reply.likeCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = AppleTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun CommentAvatar(
    avatarUrl: String?,
    username: String,
    size: androidx.compose.ui.unit.Dp = 36.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(AppleBlue),
        contentAlignment = Alignment.Center
    ) {
        if (avatarUrl != null) {
            // Would load image with Coil or similar
            // Placeholder for now
            Text(
                text = username.take(1).uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = Color.White
            )
        } else {
            Text(
                text = username.take(1).uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = Color.White
            )
        }
    }
}

@Composable
private fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = AppleBlue,
        modifier = modifier.clickable(onClick = onClick)
    )
}

private fun formatCommentTime(createdAt: String): String {
    // Simple time formatting - would be more sophisticated in production
    return createdAt.takeIf { it.isNotEmpty() } ?: "刚刚"
}

private fun formatLikeCount(count: Long): String {
    return when {
        count >= 10000 -> "${(count / 10000)}万"
        count >= 1000 -> "${(count / 1000)}千"
        else -> count.toString()
    }
}