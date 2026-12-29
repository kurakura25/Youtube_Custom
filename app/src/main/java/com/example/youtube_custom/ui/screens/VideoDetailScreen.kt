package com.example.youtube_custom.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.youtube_custom.ui.components.CompactVideoRow
import com.example.youtube_custom.ui.components.EmptyStateView
import com.example.youtube_custom.ui.components.VideoThumbnailBox
import com.example.youtube_custom.ui.theme.BrandRed
import com.example.youtube_custom.utils.Formatters
import com.example.youtube_custom.utils.ShareUtils
import com.example.youtube_custom.viewmodel.MainUiState
import kotlinx.coroutines.delay

@Composable
fun VideoDetailScreen(
    videoId: String,
    uiState: MainUiState,
    onBackClick: () -> Unit,
    onVideoClick: (String) -> Unit,
    onRecordWatch: (String) -> Unit,
    onToggleLike: (String) -> Boolean,
    onToggleDislike: (String) -> Boolean,
    onToggleSave: (String) -> Boolean,
    onToggleFavorite: (String) -> Boolean,
    onToggleSubscribe: (String) -> Boolean,
    onAddComment: (String, String) -> Boolean,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val video = uiState.videoFor(videoId)

    LaunchedEffect(videoId) {
        onRecordWatch(videoId)
    }

    if (video == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
            }
            EmptyStateView(
                icon = Icons.Filled.PlayArrow,
                title = "Không tìm thấy video",
                description = "Video này không tồn tại hoặc đã bị gỡ khỏi danh sách mẫu.",
                actionLabel = "Về trang chủ",
                onActionClick = onBackClick
            )
        }
        return
    }

    val channel = uiState.channelFor(video.channelId)
    val isLiked = uiState.likedVideoIds.contains(video.id)
    val isDisliked = uiState.dislikedVideoIds.contains(video.id)
    val isSaved = uiState.savedVideoIds.contains(video.id)
    val isFavorite = uiState.favoriteVideoIds.contains(video.id)
    val isSubscribed = channel?.let { uiState.subscribedChannelIds.contains(it.id) } ?: false
    val comments = uiState.commentsFor(video.id)
    val recommended = uiState.recommendedVideos(video.id)

    var descriptionExpanded by remember(video.id) { mutableStateOf(false) }
    var commentDraft by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        SimulatedAndFallbackPlayer(
            video = video,
            onBackClick = onBackClick
        )

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${Formatters.formatViews(video.views)} · ${video.uploadDate} · ${video.category}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActionPillButton(
                        icon = if (isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                        label = Formatters.formatCompactCount(uiState.effectiveLikeCount(video).toLong()),
                        active = isLiked,
                        onClick = {
                            val likedNow = onToggleLike(video.id)
                            onShowMessage(if (likedNow) "Đã thích video" else "Đã bỏ thích")
                        }
                    )
                    ActionPillButton(
                        icon = if (isDisliked) Icons.Filled.ThumbDown else Icons.Outlined.ThumbDown,
                        label = "Không thích",
                        active = isDisliked,
                        onClick = {
                            val dislikedNow = onToggleDislike(video.id)
                            onShowMessage(if (dislikedNow) "Đã đánh dấu không thích" else "Đã hoàn tác")
                        }
                    )
                    ActionPillButton(
                        icon = Icons.Filled.Share,
                        label = "Chia sẻ",
                        active = false,
                        onClick = {
                            ShareUtils.shareVideo(context, video, channel?.name ?: "YouTube Custom")
                        }
                    )
                    ActionPillButton(
                        icon = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        label = if (isSaved) "Đã lưu" else "Lưu video",
                        active = isSaved,
                        onClick = {
                            val savedNow = onToggleSave(video.id)
                            onShowMessage(if (savedNow) "Đã lưu vào xem sau" else "Đã xóa khỏi xem sau")
                        }
                    )
                    ActionPillButton(
                        icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        label = if (isFavorite) "Yêu thích" else "Yêu thích",
                        active = isFavorite,
                        onClick = {
                            val favNow = onToggleFavorite(video.id)
                            onShowMessage(if (favNow) "Đã thêm vào yêu thích" else "Đã xóa khỏi yêu thích")
                        }
                    )
                }
            }

            if (channel != null) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChannelAvatar(
                            name = channel.name,
                            colorHex = channel.badgeColorHex,
                            size = 42.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = channel.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = Formatters.formatSubscribers(uiState.effectiveSubscriberCount(channel)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = {
                                val subbed = onToggleSubscribe(channel.id)
                                onShowMessage(if (subbed) "Đã đăng ký ${channel.name}" else "Đã hủy đăng ký ${channel.name}")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSubscribed) MaterialTheme.colorScheme.surfaceVariant else BrandRed,
                                contentColor = if (isSubscribed) MaterialTheme.colorScheme.onBackground else Color.White
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (isSubscribed) "Đã đăng ký" else "Đăng ký",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { descriptionExpanded = !descriptionExpanded },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = video.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = if (descriptionExpanded) Int.MAX_VALUE else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (descriptionExpanded) "Thu gọn" else "Xem thêm mô tả",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrandRed
                        )
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Bình luận (${comments.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it },
                            placeholder = { Text("Viết bình luận của bạn...") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (onAddComment(video.id, commentDraft)) {
                                    commentDraft = ""
                                    onShowMessage("Đã gửi bình luận")
                                } else {
                                    onShowMessage("Vui lòng nhập nội dung bình luận")
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Gửi bình luận",
                                tint = BrandRed
                            )
                        }
                    }
                }
            }

            items(comments, key = { it.id }) { comment ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    ChannelAvatar(name = comment.username, colorHex = 0xFF3F3F46, size = 34.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${comment.username} · ${comment.createdAt}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = comment.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Text(
                    text = "Video đề xuất",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }

            items(recommended, key = { "rec_${it.id}" }) { recVideo ->
                CompactVideoRow(
                    video = recVideo,
                    channel = uiState.channelFor(recVideo.channelId),
                    onClick = { onVideoClick(recVideo.id) }
                )
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SimulatedAndFallbackPlayer(
    video: Video,
    onBackClick: () -> Unit
) {
    var isPlaying by remember(video.id) { mutableStateOf(true) }
    var elapsedSeconds by remember(video.id) { mutableIntStateOf(0) }
    val totalSeconds = video.durationSeconds.coerceAtLeast(1)

    LaunchedEffect(video.id, isPlaying) {
        while (isPlaying && elapsedSeconds < totalSeconds) {
            delay(1000L)
            elapsedSeconds += 1
        }
        if (elapsedSeconds >= totalSeconds) {
            isPlaying = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .background(Color.Black)
    ) {
        VideoThumbnailBox(
            video = video,
            modifier = Modifier.fillMaxSize(),
            showDuration = false
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.55f),
                            Color.Black.copy(alpha = 0.25f),
                            Color.Black.copy(alpha = 0.78f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .align(Alignment.TopStart),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = Color.White
                )
            }
            Text(
                text = if (isPlaying) "Đang phát mô phỏng" else "Đã tạm dừng",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.9f)
            )
        }

        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.6f))
                .align(Alignment.Center)
                .clickable {
                    if (elapsedSeconds >= totalSeconds) {
                        elapsedSeconds = 0
                        isPlaying = true
                    } else {
                        isPlaying = !isPlaying
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when {
                    elapsedSeconds >= totalSeconds -> Icons.Filled.Replay
                    isPlaying -> Icons.Filled.Pause
                    else -> Icons.Filled.PlayArrow
                },
                contentDescription = if (isPlaying) "Tạm dừng" else "Phát",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Slider(
                value = elapsedSeconds.toFloat(),
                onValueChange = { elapsedSeconds = it.toInt() },
                valueRange = 0f..totalSeconds.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = BrandRed,
                    activeTrackColor = BrandRed,
                    inactiveTrackColor = Color.White.copy(alpha = 0.35f)
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${Formatters.formatDurationSeconds(elapsedSeconds)} / ${video.duration}",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium)
                )
                Text(
                    text = "Chế độ mô phỏng an toàn",
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun ActionPillButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) BrandRed else MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) BrandRed else MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
        }
    }
}
