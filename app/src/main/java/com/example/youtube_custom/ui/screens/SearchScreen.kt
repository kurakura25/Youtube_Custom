package com.example.youtube_custom.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.youtube_custom.data.model.VideoCategories
import com.example.youtube_custom.ui.components.CategoryFilterRow
import com.example.youtube_custom.ui.components.CompactVideoRow
import com.example.youtube_custom.ui.components.EmptyStateView
import com.example.youtube_custom.viewmodel.MainUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    uiState: MainUiState,
    onBackClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    onCommitSearch: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onRemoveHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    onVideoClick: (String) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val results = uiState.filteredSearchResults
    val hasActiveQuery = uiState.searchQuery.isNotBlank() || uiState.searchCategory != VideoCategories.ALL

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            TextField(
                value = uiState.searchQuery,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Tìm kiếm video hoặc tên kênh...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Xóa từ khóa"
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        onCommitSearch(uiState.searchQuery)
                        focusManager.clearFocus()
                    }
                )
            )
        }

        CategoryFilterRow(
            categories = VideoCategories.items,
            selectedCategory = uiState.searchCategory,
            onCategorySelected = onCategorySelected
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            if (!hasActiveQuery) {
                if (uiState.searchHistory.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tìm kiếm gần đây",
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(onClick = onClearHistory) {
                                Text("Xóa tất cả")
                            }
                        }
                    }
                    items(uiState.searchHistory, key = { it.id }) { historyItem ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCommitSearch(historyItem.keyword)
                                    focusManager.clearFocus()
                                }
                                .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = historyItem.keyword,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onRemoveHistory(historyItem.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Xóa lịch sử"
                                )
                            }
                        }
                    }
                }

                item {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Gợi ý tìm kiếm",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.suggestedKeywords.forEach { keyword ->
                                SuggestionChip(
                                    onClick = {
                                        onCommitSearch(keyword)
                                        focusManager.clearFocus()
                                    },
                                    label = { Text(keyword) }
                                )
                            }
                        }
                    }
                }
            } else if (results.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Filled.Search,
                        title = "Không tìm thấy kết quả phù hợp",
                        description = "Thử tìm với từ khóa khác hoặc đặt lại bộ lọc danh mục.",
                        actionLabel = "Đặt lại tìm kiếm",
                        onActionClick = {
                            onQueryChange("")
                            onCategorySelected(VideoCategories.ALL)
                        }
                    )
                }
            } else {
                item {
                    Text(
                        text = "${results.size} kết quả tìm kiếm",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
                items(results, key = { it.id }) { video ->
                    CompactVideoRow(
                        video = video,
                        channel = uiState.channelFor(video.channelId),
                        onClick = {
                            if (uiState.searchQuery.isNotBlank()) {
                                onCommitSearch(uiState.searchQuery)
                            }
                            onVideoClick(video.id)
                        }
                    )
                }
            }
        }
    }
}
