package com.example.youtube_custom.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.youtube_custom.ui.components.CompactVideoRow
import com.example.youtube_custom.ui.components.EmptyStateView
import com.example.youtube_custom.ui.theme.BrandRed
import com.example.youtube_custom.viewmodel.MainUiState

@Composable
fun LibraryScreen(
    uiState: MainUiState,
    onVideoClick: (String) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onRemoveSaved: (String) -> Unit,
    onRemoveHistoryItem: (String) -> Unit,
    onClearWatchHistory: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var confirmClearHistory by remember { mutableStateOf(false) }

    val historyVideos = uiState.watchHistory.mapNotNull { uiState.videoFor(it.videoId) }
    val likedVideos = uiState.likedVideoIds.mapNotNull { uiState.videoFor(it) }
    val savedVideos = uiState.savedVideoIds.mapNotNull { uiState.videoFor(it) }
    val favoriteVideos = uiState.favoriteVideoIds.mapNotNull { uiState.videoFor(it) }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Thư viện",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            // 1. Recently watched
            item {
                LibrarySectionHeader(
                    title = "Video đã xem gần đây",
                    subtitle = "${historyVideos.take(3).size} video"
                )
            }
            if (historyVideos.isEmpty()) {
                item {
                    LibraryEmptyLine("Bạn chưa xem video nào gần đây.")
                }
            } else {
                items(historyVideos.take(3), key = { "recent_${it.id}" }) { video ->
                    CompactVideoRow(
                        video = video,
                        channel = uiState.channelFor(video.channelId),
                        onClick = { onVideoClick(video.id) }
                    )
                }
            }

            // 2. Liked videos
            item {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(top = 8.dp))
                LibrarySectionHeader(
                    title = "Video đã thích",
                    subtitle = "${likedVideos.size} video"
                )
            }
            if (likedVideos.isEmpty()) {
                item { LibraryEmptyLine("Nhấn Thích trên video để lưu vào mục này.") }
            } else {
                items(likedVideos, key = { "liked_${it.id}" }) { video ->
                    CompactVideoRow(
                        video = video,
                        channel = uiState.channelFor(video.channelId),
                        onClick = { onVideoClick(video.id) }
                    )
                }
            }

            // 3. Saved videos
            item {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(top = 8.dp))
                LibrarySectionHeader(
                    title = "Video đã lưu",
                    subtitle = "${savedVideos.size} video"
                )
            }
            if (savedVideos.isEmpty()) {
                item { LibraryEmptyLine("Chưa có video nào trong danh sách xem sau.") }
            } else {
                items(savedVideos, key = { "saved_${it.id}" }) { video ->
                    CompactVideoRow(
                        video = video,
                        channel = uiState.channelFor(video.channelId),
                        onClick = { onVideoClick(video.id) },
                        trailingContent = {
                            IconButton(onClick = {
                                onRemoveSaved(video.id)
                                onShowMessage("Đã xóa khỏi video đã lưu")
                            }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Xóa khỏi đã lưu")
                            }
                        }
                    )
                }
            }

            // 4. Favorites
            item {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(top = 8.dp))
                LibrarySectionHeader(
                    title = "Danh sách video yêu thích",
                    subtitle = "${favoriteVideos.size} video"
                )
            }
            if (favoriteVideos.isEmpty()) {
                item { LibraryEmptyLine("Chưa có video yêu thích nào.") }
            } else {
                items(favoriteVideos, key = { "fav_${it.id}" }) { video ->
                    CompactVideoRow(
                        video = video,
                        channel = uiState.channelFor(video.channelId),
                        onClick = { onVideoClick(video.id) },
                        trailingContent = {
                            IconButton(onClick = {
                                onRemoveFavorite(video.id)
                                onShowMessage("Đã xóa khỏi danh sách yêu thích")
                            }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Xóa khỏi yêu thích",
                                    tint = BrandRed
                                )
                            }
                        }
                    )
                }
            }

            // 5. Full watch history
            item {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(top = 8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Lịch sử xem", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${historyVideos.size} mục",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (historyVideos.isNotEmpty()) {
                        TextButton(onClick = { confirmClearHistory = true }) {
                            Text("Xóa lịch sử", color = BrandRed)
                        }
                    }
                }
            }
            if (historyVideos.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Outlined.VideoLibrary,
                        title = "Lịch sử xem trống",
                        description = "Khi bạn mở video, ứng dụng sẽ tự động ghi lại tại đây."
                    )
                }
            } else {
                items(historyVideos, key = { "hist_${it.id}" }) { video ->
                    CompactVideoRow(
                        video = video,
                        channel = uiState.channelFor(video.channelId),
                        onClick = { onVideoClick(video.id) },
                        trailingContent = {
                            IconButton(onClick = {
                                onRemoveHistoryItem(video.id)
                                onShowMessage("Đã xóa khỏi lịch sử xem")
                            }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Xóa mục lịch sử")
                            }
                        }
                    )
                }
            }
        }
    }

    if (confirmClearHistory) {
        AlertDialog(
            onDismissRequest = { confirmClearHistory = false },
            title = { Text("Xóa toàn bộ lịch sử xem?") },
            text = { Text("Thao tác này sẽ xóa tất cả video đã lưu trong lịch sử xem cục bộ của bạn.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearWatchHistory()
                        confirmClearHistory = false
                        onShowMessage("Đã xóa toàn bộ lịch sử xem")
                    }
                ) {
                    Text("Xóa tất cả", color = BrandRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearHistory = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
private fun LibrarySectionHeader(title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LibraryEmptyLine(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
    )
}
