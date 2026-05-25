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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dramaapp.domain.model.Comment
import com.example.dramaapp.ui.theme.AppleBackground
import com.example.dramaapp.ui.theme.AppleBlue
import com.example.dramaapp.ui.theme.AppleCardBackground
import com.example.dramaapp.ui.theme.AppleDivider
import com.example.dramaapp.ui.theme.AppleTextPrimary
import com.example.dramaapp.ui.theme.AppleTextSecondary

enum class CommentSortType {
    HOT,
    NEWEST
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentSheet(
    comments: List<Comment>,
    commentCount: Long,
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onSortChange: (CommentSortType) -> Unit,
    currentSort: CommentSortType,
    onCommentSubmit: (String) -> Unit,
    onLikeComment: (Long) -> Unit,
    onReplyComment: (Comment) -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    var inputText by remember { mutableStateOf("") }
    var replyingTo by remember { mutableStateOf<Comment?>(null) }

    if (isVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = AppleCardBackground,
            modifier = modifier
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // Header
                CommentSheetHeader(
                    commentCount = commentCount,
                    currentSort = currentSort,
                    onSortChange = onSortChange,
                    onCloseClick = onDismiss
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Comments list
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(
                        items = comments,
                        key = { it.id }
                    ) { comment ->
                        CommentItem(
                            comment = comment,
                            onLikeClick = { onLikeComment(comment.id) },
                            onReplyClick = {
                                replyingTo = comment
                                onReplyComment(comment)
                            }
                        )
                    }
                }

                // Input bar
                CommentInputBar(
                    inputText = inputText,
                    onInputChange = { inputText = it },
                    onSubmit = {
                        if (inputText.isNotBlank()) {
                            onCommentSubmit(inputText)
                            inputText = ""
                            replyingTo = null
                        }
                    },
                    replyingTo = replyingTo,
                    onCancelReply = { replyingTo = null },
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                )
            }
        }
    }
}

@Composable
private fun CommentSheetHeader(
    commentCount: Long,
    currentSort: CommentSortType,
    onSortChange: (CommentSortType) -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Comment count
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "评论",
                style = MaterialTheme.typography.titleMedium,
                color = AppleTextPrimary
            )
            Text(
                text = "(${formatCommentCount(commentCount)})",
                style = MaterialTheme.typography.titleMedium,
                color = AppleTextSecondary
            )
        }

        // Sort toggle
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SortTab(
                text = "最热",
                isSelected = currentSort == CommentSortType.HOT,
                onClick = { onSortChange(CommentSortType.HOT) }
            )
            SortTab(
                text = "最新",
                isSelected = currentSort == CommentSortType.NEWEST,
                onClick = { onSortChange(CommentSortType.NEWEST) }
            )
        }

        // Close button
        IconButton(
            onClick = onCloseClick,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close",
                tint = AppleTextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SortTab(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = if (isSelected) AppleBlue else AppleTextSecondary,
        modifier = modifier.clickable(onClick = onClick)
    )
}

@Composable
private fun CommentInputBar(
    inputText: String,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    replyingTo: Comment?,
    onCancelReply: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Reply indicator
        if (replyingTo != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = AppleBackground
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "回复 @${replyingTo.username}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AppleBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onCancelReply,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cancel reply",
                            tint = AppleTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Input field
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(AppleBackground)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BasicTextField(
                value = inputText,
                onValueChange = onInputChange,
                modifier = Modifier.weight(1f),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = AppleTextPrimary
                ),
                cursorBrush = SolidColor(AppleBlue),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (inputText.isEmpty()) {
                            Text(
                                text = "说点什么...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppleTextSecondary
                            )
                        }
                        innerTextField()
                    }
                }
            )

            // Send button
            IconButton(
                onClick = onSubmit,
                enabled = inputText.isNotBlank(),
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        color = if (inputText.isNotBlank()) AppleBlue
                                else AppleDivider
                    )
            ) {
                Icon(
                    imageVector = Icons.Filled.Send,
                    contentDescription = "Send",
                    tint = if (inputText.isNotBlank()) Color.White
                           else AppleTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun formatCommentCount(count: Long): String {
    return when {
        count >= 10000 -> "${(count / 10000)}万"
        count >= 1000 -> "${(count / 1000)}千"
        else -> count.toString()
    }
}