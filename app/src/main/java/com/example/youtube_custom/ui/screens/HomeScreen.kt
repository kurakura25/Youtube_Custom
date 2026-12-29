package com.example.youtube_custom.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.youtube_custom.data.model.Video
import com.example.youtube_custom.data.model.VideoCategories
import com.example.youtube_custom.ui.components.CategoryFilterRow
import com.example.youtube_custom.ui.components.EmptyStateView
import com.example.youtube_custom.ui.components.HomeTopBar
import com.example.youtube_custom.ui.components.NotificationsSheet
import com.example.youtube_custom.ui.components.VideoCard
import com.example.youtube_custom.ui.components.VideoOptionsSheet
import com.example.youtube_custom.ui.theme.BrandRed
import com.example.youtube_custom.utils.ShareUtils
import com.example.youtube_custom.viewmodel.MainUiState

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onCategorySelected: (String) -> Unit,
    onVideoClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    onToggleSave: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedMenuVideo by remember { mutableStateOf<Video?>(null) }
    var showNotifications by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        HomeTopBar(
            user = uiState.user,
            onSearchClick = onSearchClick,
            onNotificationsClick = { showNotifications = true },
            onProfileClick = onProfileClick
        )

        CategoryFilterRow(
            categories = VideoCategories.items,
            selectedCategory = uiState.selectedCategory,
            onCategorySelected = onCategorySelected
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        when {
            uiState.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandRed)
                }
            }

            uiState.errorMessage != null -> {
                EmptyStateView(
                    icon = Icons.Outlined.VideoLibrary,
                    title = "Không thể tải dữ liệu",
                    description = uiState.errorMessage
                )
            }

            uiState.filteredHomeVideos.isEmpty() -> {
                EmptyStateView(
                    icon = Icons.Outlined.VideoLibrary,
                    title = "Chưa có video trong danh mục này",
                    description = "Chọn danh mục Tất cả để khám phá toàn bộ video mẫu.",
                    actionLabel = "Xem tất cả",
                    onActionClick = { onCategorySelected(VideoCategories.ALL) }
                )
            }

            else -> {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(uiState.filteredHomeVideos, key = { it.id }) { video ->
                        VideoCard(
                            video = video,
                            channel = uiState.channelFor(video.channelId),
                            onClick = { onVideoClick(video.id) },
                            onMenuClick = { selectedMenuVideo = video }
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }

    selectedMenuVideo?.let { video ->
        val channelName = uiState.channelFor(video.channelId)?.name ?: "YouTube Custom"
        val isSaved = uiState.savedVideoIds.contains(video.id)
        val isFavorite = uiState.favoriteVideoIds.contains(video.id)
        VideoOptionsSheet(
            video = video,
            isSaved = isSaved,
            isFavorite = isFavorite,
            onToggleSave = {
                onToggleSave(video.id)
                onShowMessage(if (isSaved) "Đã xóa khỏi danh sách xem sau" else "Đã lưu vào xem sau")
            },
            onToggleFavorite = {
                onToggleFavorite(video.id)
                onShowMessage(if (isFavorite) "Đã xóa khỏi yêu thích" else "Đã thêm vào yêu thích")
            },
            onShare = {
                ShareUtils.shareVideo(context, video, channelName)
            },
            onDismiss = { selectedMenuVideo = null }
        )
    }

    if (showNotifications) {
        NotificationsSheet(
            notifications = uiState.notifications,
            notificationsEnabled = uiState.notificationsEnabled,
            onNotificationClick = onVideoClick,
            onDismiss = { showNotifications = false }
        )
    }
}
