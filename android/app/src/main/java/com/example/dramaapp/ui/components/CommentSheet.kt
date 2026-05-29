package com.example.dramaapp.ui.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dramaapp.domain.model.Comment
import com.example.dramaapp.ui.theme.AppleBackground
import com.example.dramaapp.ui.theme.AppleBlue
import com.example.dramaapp.ui.theme.AppleCardBackground
import com.example.dramaapp.ui.theme.AppleDivider
import com.example.dramaapp.ui.theme.AppleTextPrimary
import com.example.dramaapp.ui.theme.AppleTextSecondary

private const val TAG = "CommentSheet"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentSheet(
    comments: List<Comment>,
    commentCount: Int,
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onCommentSubmit: (String, Long?, String?) -> Unit
) {
    Log.d(TAG, "CommentSheet: isVisible=$isVisible, comments=${comments.size}, commentCount=$commentCount")

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var inputText by remember { mutableStateOf("") }
    var replyingTo by remember { mutableStateOf<Comment?>(null) }

    if (isVisible) {
        Log.d(TAG, "CommentSheet: 显示弹窗")
        ModalBottomSheet(
            onDismissRequest = {
                Log.d(TAG, "CommentSheet: onDismissRequest")
                onDismiss()
            },
            sheetState = sheetState,
            containerColor = AppleCardBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                CommentSheetHeader(
                    commentCount = commentCount,
                    onCloseClick = {
                        Log.d(TAG, "CommentSheet: close click")
                        onDismiss()
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 显示评论数量信息
                if (comments.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "暂无评论，快来发表第一条评论吧！",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppleTextSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = comments, key = { it.id }) { comment ->
                            Log.d(TAG, "CommentSheet: 显示评论 id=${comment.id}, content=${comment.content}")
                            CommentItem(
                                comment = comment,
                                onReplyClick = {
                                    Log.d(TAG, "CommentSheet: 点击回复评论 id=${comment.id}")
                                    replyingTo = comment
                                }
                            )
                        }
                    }
                }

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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "回复",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AppleTextSecondary
                                )
                                Text(
                                    text = "@${replyingTo!!.userName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AppleBlue,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            IconButton(
                                onClick = { replyingTo = null },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Close,
                                    "取消回复",
                                    tint = AppleTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                CommentInputBar(
                    inputText = inputText,
                    onInputChange = { inputText = it },
                    onSubmit = {
                        if (inputText.isNotBlank()) {
                            Log.d(TAG, "onSubmit: inputText=$inputText, replyingTo=${replyingTo?.id}")
                            onCommentSubmit(inputText, replyingTo?.id, replyingTo?.userName)
                            inputText = ""
                            replyingTo = null
                        }
                    },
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
    commentCount: Int,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "评论",
                style = MaterialTheme.typography.titleMedium,
                color = AppleTextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "($commentCount)",
                style = MaterialTheme.typography.titleMedium,
                color = AppleTextSecondary
            )
        }

        IconButton(
            onClick = onCloseClick,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                Icons.Filled.Close,
                "关闭",
                tint = AppleTextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun CommentInputBar(
    inputText: String,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(AppleBackground)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BasicTextField(
            value = inputText,
            onValueChange = onInputChange,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 24.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = AppleTextPrimary),
            cursorBrush = SolidColor(AppleBlue),
            singleLine = false,
            maxLines = 4,
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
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

        IconButton(
            onClick = onSubmit,
            enabled = inputText.isNotBlank(),
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color = if (inputText.isNotBlank()) AppleBlue else AppleDivider)
        ) {
            Icon(
                Icons.Filled.Send,
                contentDescription = "发送",
                tint = if (inputText.isNotBlank()) Color.White else AppleTextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}