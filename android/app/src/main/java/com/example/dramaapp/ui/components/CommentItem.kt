package com.example.dramaapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.dramaapp.domain.model.Comment
import com.example.dramaapp.ui.theme.AppleBlue
import com.example.dramaapp.ui.theme.AppleDivider
import com.example.dramaapp.ui.theme.AppleTextPrimary
import com.example.dramaapp.ui.theme.AppleTextSecondary
import com.example.dramaapp.util.Constants

@Composable
fun CommentItem(
    comment: Comment,
    onReplyClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // 处理头像URL - MinIO云存储或本地后端静态文件
    val fullAvatarUrl = remember(comment.avatarUrl) {
        comment.avatarUrl?.let { url ->
            when {
                // MinIO 完整URL直接使用
                url.startsWith("http") -> url
                // 本地后端路径
                url.startsWith("/") -> "${Constants.BASE_URL}$url"
                // 其他情况尝试作为MinIO路径
                else -> "${Constants.MINIO_URL}/drama-videos/avatars/$url"
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 头像
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(AppleBlue),
                contentAlignment = Alignment.Center
            ) {
                if (fullAvatarUrl != null) {
                    AsyncImage(
                        model = fullAvatarUrl,
                        contentDescription = "头像",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = comment.userName.take(1).uppercase(),
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = comment.userName,
                        style = MaterialTheme.typography.titleSmall,
                        color = AppleTextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    // 显示用户ID
                    comment.userId?.let { uid ->
                        Text(
                            text = "ID:$uid",
                            style = MaterialTheme.typography.labelSmall,
                            color = AppleTextSecondary
                        )
                    }
                }

                Text(
                    text = comment.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppleTextPrimary,
                    maxLines = 10,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = formatCommentTime(comment.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = AppleTextSecondary
                    )

                    Text(
                        text = "回复",
                        style = MaterialTheme.typography.labelSmall,
                        color = AppleBlue,
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onReplyClick
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Divider(color = AppleDivider)
        Spacer(modifier = Modifier.height(12.dp))
    }
}

private fun formatCommentTime(createdAt: String): String {
    return createdAt.takeIf { it.isNotEmpty() } ?: "刚刚"
}