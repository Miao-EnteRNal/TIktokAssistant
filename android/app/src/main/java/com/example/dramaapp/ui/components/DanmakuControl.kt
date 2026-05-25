package com.example.dramaapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.dramaapp.domain.model.DanmakuSize
import com.example.dramaapp.ui.theme.AppleBlue
import com.example.dramaapp.ui.theme.AppleCardBackground
import com.example.dramaapp.ui.theme.AppleDivider
import com.example.dramaapp.ui.theme.AppleTextPrimary
import com.example.dramaapp.ui.theme.AppleTextSecondary

@Composable
fun DanmakuControl(
    isVisible: Boolean,
    onVisibilityChange: (Boolean) -> Unit,
    fontSize: DanmakuSize,
    onFontSizeChange: (DanmakuSize) -> Unit,
    transparency: Float,
    onTransparencyChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        color = AppleCardBackground,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Visibility toggle
            IconButton(
                onClick = { onVisibilityChange(!isVisible) },
                modifier = Modifier
                    .background(
                        color = if (isVisible) AppleBlue.copy(alpha = 0.2f)
                                else AppleDivider,
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = if (isVisible) Icons.Filled.Visibility
                                  else Icons.Filled.VisibilityOff,
                    contentDescription = if (isVisible) "Hide danmaku" else "Show danmaku",
                    tint = if (isVisible) AppleBlue else AppleTextSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Size buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DanmakuSizeButton(
                    text = "小",
                    isSelected = fontSize == DanmakuSize.SMALL,
                    onClick = { onFontSizeChange(DanmakuSize.SMALL) }
                )
                DanmakuSizeButton(
                    text = "中",
                    isSelected = fontSize == DanmakuSize.MEDIUM,
                    onClick = { onFontSizeChange(DanmakuSize.MEDIUM) }
                )
                DanmakuSizeButton(
                    text = "大",
                    isSelected = fontSize == DanmakuSize.LARGE,
                    onClick = { onFontSizeChange(DanmakuSize.LARGE) }
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Transparency slider (compact)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "透明度",
                    style = MaterialTheme.typography.labelSmall,
                    color = AppleTextSecondary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Slider(
                    value = transparency,
                    onValueChange = onTransparencyChange,
                    valueRange = 0.3f..1f,
                    modifier = Modifier.weight(1f).height(24.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = AppleBlue,
                        activeTrackColor = AppleBlue,
                        inactiveTrackColor = AppleDivider
                    )
                )
            }
        }
    }
}

@Composable
private fun DanmakuSizeButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextButton(
        onClick = onClick,
        modifier = modifier
            .background(
                color = if (isSelected) AppleBlue.copy(alpha = 0.2f)
                        else Color.Transparent,
                shape = RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) AppleBlue else AppleTextSecondary
        )
    }
}

@Composable
fun DanmakuControlExpanded(
    isVisible: Boolean,
    onVisibilityChange: (Boolean) -> Unit,
    fontSize: DanmakuSize,
    onFontSizeChange: (DanmakuSize) -> Unit,
    transparency: Float,
    onTransparencyChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var localVisibility by remember { mutableStateOf(isVisible) }
    var localFontSize by remember { mutableStateOf(fontSize) }
    var localTransparency by remember { mutableFloatStateOf(transparency) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = AppleCardBackground,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with visibility toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "弹幕设置",
                    style = MaterialTheme.typography.titleMedium,
                    color = AppleTextPrimary
                )

                // Visibility toggle button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (localVisibility) "显示" else "隐藏",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppleTextSecondary
                    )
                    IconButton(
                        onClick = {
                            localVisibility = !localVisibility
                            onVisibilityChange(localVisibility)
                        },
                        modifier = Modifier
                            .background(
                                color = if (localVisibility) AppleBlue
                                        else AppleDivider,
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = if (localVisibility) Icons.Filled.Visibility
                                          else Icons.Filled.VisibilityOff,
                            contentDescription = "Toggle danmaku visibility",
                            tint = if (localVisibility) Color.White else AppleTextSecondary
                        )
                    }
                }
            }

            // Size selection
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "字体大小",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppleTextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DanmakuSizeChip(
                        text = "小",
                        isSelected = localFontSize == DanmakuSize.SMALL,
                        onClick = {
                            localFontSize = DanmakuSize.SMALL
                            onFontSizeChange(DanmakuSize.SMALL)
                        }
                    )
                    DanmakuSizeChip(
                        text = "中",
                        isSelected = localFontSize == DanmakuSize.MEDIUM,
                        onClick = {
                            localFontSize = DanmakuSize.MEDIUM
                            onFontSizeChange(DanmakuSize.MEDIUM)
                        }
                    )
                    DanmakuSizeChip(
                        text = "大",
                        isSelected = localFontSize == DanmakuSize.LARGE,
                        onClick = {
                            localFontSize = DanmakuSize.LARGE
                            onFontSizeChange(DanmakuSize.LARGE)
                        }
                    )
                }
            }

            // Transparency slider
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "透明度",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppleTextSecondary
                    )
                    Text(
                        text = "${((localTransparency * 100).toInt())}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppleBlue
                    )
                }

                Slider(
                    value = localTransparency,
                    onValueChange = { newValue ->
                        localTransparency = newValue
                        onTransparencyChange(newValue)
                    },
                    valueRange = 0.3f..1f,
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = AppleBlue,
                        activeTrackColor = AppleBlue,
                        inactiveTrackColor = AppleDivider
                    )
                )
            }
        }
    }
}

@Composable
private fun DanmakuSizeChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) AppleBlue else AppleDivider,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) Color.White else AppleTextPrimary
            )
        }
    }
}