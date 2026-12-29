package com.example.youtube_custom.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.youtube_custom.ui.components.ChannelAvatar
import com.example.youtube_custom.ui.components.CompactVideoRow
import com.example.youtube_custom.ui.components.EmptyStateView
import com.example.youtube_custom.utils.Formatters
import com.example.youtube_custom.viewmodel.MainUiState

@Composable
fun SubscriptionScreen(
    uiState: MainUiState,
    onVideoClick: (String) -> Unit,
    onUnsubscribe: (String) -> Unit,
    onExploreHome: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val channels = uiState.subscribedChannels

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = "Kênh đã đăng ký",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${channels.size} kênh đang theo dõi",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        if (channels.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.Subscriptions,
                title = "Chưa có kênh nào được đăng ký",
                description = "Hãy khám phá Trang chủ và đăng ký những kênh bạn yêu thích để theo dõi video mới nhất.",
                actionLabel = "Khám phá video",
                onActionClick = onExploreHome,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(channels, key = { it.id }) { channel ->
                    val latestVideo = uiState.latestVideoForChannel(channel.id)
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ChannelAvatar(
                                    name = channel.name,
                                    colorHex = channel.badgeColorHex,
                                    size = 46.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = channel.name,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = Formatters.formatSubscribers(uiState.effectiveSubscriberCount(channel)),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    onUnsubscribe(channel.id)
                                    onShowMessage("Đã hủy đăng ký ${channel.name}")
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.onBackground
                                )
                            ) {
                                Text("Hủy đăng ký")
                            }
                        }
                        if (latestVideo != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            CompactVideoRow(
                                video = latestVideo,
                                channel = channel,
                                onClick = { onVideoClick(latestVideo.id) }
                            )
                        }
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}
