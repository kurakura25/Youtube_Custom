package com.example.youtube_custom.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.youtube_custom.data.model.Video
import com.example.youtube_custom.ui.components.ChannelAvatar
import com.example.youtube_custom.ui.components.EmptyStateView
import com.example.youtube_custom.ui.theme.BrandRed
import com.example.youtube_custom.utils.Formatters
import com.example.youtube_custom.utils.ShareUtils
import com.example.youtube_custom.viewmodel.MainUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortsScreen(
    uiState: MainUiState,
    onQueryChange: (String) -> Unit,
    onToggleLike: (String) -> Boolean,
    onToggleSubscribe: (String) -> Boolean,
    onAddComment: (String, String) -> Boolean,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val shorts = uiState.filteredShorts
    var showSearch by remember { mutableStateOf(false) }
    var activeCommentVideo by remember { mutableStateOf<Video?>(null) }
    var commentDraft by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (shorts.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.PlayArrow,
                title = "Không tìm thấy Shorts phù hợp",
                description = "Xóa từ khóa tìm kiếm để xem lại toàn bộ video ngắn.",
                actionLabel = "Xem tất cả Shorts",
                onActionClick = { onQueryChange("") }
            )
        } else {
            val pagerState = rememberPagerState(pageCount = { shorts.size })
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val shortItem = shorts[page]
                val channel = uiState.channelFor(shortItem.channelId)
                val isLiked = uiState.likedVideoIds.contains(shortItem.id)
                val isSubscribed = channel?.let { uiState.subscribedChannelIds.contains(it.id) } ?: false
                val commentCount = uiState.commentsFor(shortItem.id).size

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(shortItem.accentStartHex),
                                    Color(shortItem.accentEndHex),
                                    Color.Black
                                )
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .align(Alignment.Center),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Đang phát Shorts",
                            tint = Color.White,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    // Bottom gradient scrim for readable Vietnamese text
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.86f))
                                )
                            )
                    )

                    // Right action rail
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 12.dp, bottom = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        ShortActionIcon(
                            icon = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            label = Formatters.formatCompactCount(uiState.effectiveLikeCount(shortItem).toLong()),
                            tint = if (isLiked) BrandRed else Color.White,
                            onClick = {
                                val likedNow = onToggleLike(shortItem.id)
                                onShowMessage(if (likedNow) "Đã thích Shorts" else "Đã bỏ thích")
                            }
                        )
                        ShortActionIcon(
                            icon = Icons.Filled.Comment,
                            label = commentCount.toString(),
                            tint = Color.White,
                            onClick = { activeCommentVideo = shortItem }
                        )
                        ShortActionIcon(
                            icon = Icons.Filled.Share,
                            label = "Chia sẻ",
                            tint = Color.White,
                            onClick = {
                                ShareUtils.shareVideo(context, shortItem, channel?.name ?: "YouTube Custom")
                            }
                        )
                    }

                    // Creator info & title
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(0.78f)
                            .padding(start = 16.dp, bottom = 24.dp)
                    ) {
                        if (channel != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ChannelAvatar(
                                    name = channel.name,
                                    colorHex = channel.badgeColorHex,
                                    size = 36.dp
                                )
                                Text(
                                    text = channel.name,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Button(
                                    onClick = {
                                        val subbed = onToggleSubscribe(channel.id)
                                        onShowMessage(if (subbed) "Đã đăng ký ${channel.name}" else "Đã hủy đăng ký")
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSubscribed) Color.White.copy(alpha = 0.25f) else BrandRed
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (isSubscribed) "Đã đăng ký" else "Đăng ký",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = shortItem.title,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${shortItem.category} · ${Formatters.formatViews(shortItem.views)}",
                            color = Color.White.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Top Shorts header & search toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (showSearch) {
                TextField(
                    value = uiState.shortsQuery,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Tìm Shorts...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Black.copy(alpha = 0.65f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.65f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    trailingIcon = {
                        IconButton(onClick = {
                            onQueryChange("")
                            showSearch = false
                        }) {
                            Icon(Icons.Filled.Close, contentDescription = "Đóng tìm kiếm", tint = Color.White)
                        }
                    }
                )
            } else {
                Text(
                    text = "Shorts",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium
                )
                IconButton(onClick = { showSearch = true }) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Tìm kiếm Shorts",
                        tint = Color.White
                    )
                }
            }
        }
    }

    activeCommentVideo?.let { shortVideo ->
        val comments = uiState.commentsFor(shortVideo.id)
        ModalBottomSheet(
            onDismissRequest = { activeCommentVideo = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                Text(
                    text = "Bình luận (${comments.size})",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    if (comments.isEmpty()) {
                        item {
                            Text(
                                text = "Chưa có bình luận nào. Hãy là người đầu tiên chia sẻ cảm nghĩ!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }
                    } else {
                        items(comments, key = { it.id }) { comment ->
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    text = "${comment.username} · ${comment.createdAt}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = comment.content,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = commentDraft,
                        onValueChange = { commentDraft = it },
                        placeholder = { Text("Thêm bình luận...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = {
                        if (onAddComment(shortVideo.id, commentDraft)) {
                            commentDraft = ""
                            onShowMessage("Đã đăng bình luận")
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Gửi", tint = BrandRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortActionIcon(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.42f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
