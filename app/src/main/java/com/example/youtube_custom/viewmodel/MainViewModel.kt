package com.example.youtube_custom.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.youtube_custom.data.local.LocalPreferencesDataStore
import com.example.youtube_custom.data.model.AppNotification
import com.example.youtube_custom.data.model.Channel
import com.example.youtube_custom.data.model.Comment
import com.example.youtube_custom.data.model.SearchHistory
import com.example.youtube_custom.data.model.User
import com.example.youtube_custom.data.model.Video
import com.example.youtube_custom.data.model.VideoCategories
import com.example.youtube_custom.data.model.WatchHistoryEntry
import com.example.youtube_custom.data.repository.SampleDataSource
import com.example.youtube_custom.data.repository.YouTubeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class MainUiState(
    val isLoading: Boolean = true,
    val videos: List<Video> = emptyList(),
    val shorts: List<Video> = emptyList(),
    val channels: List<Channel> = emptyList(),
    val seedComments: List<Comment> = emptyList(),
    val userComments: List<Comment> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val suggestedKeywords: List<String> = emptyList(),
    val selectedCategory: String = VideoCategories.ALL,
    val searchQuery: String = "",
    val searchCategory: String = VideoCategories.ALL,
    val shortsQuery: String = "",
    val likedVideoIds: Set<String> = emptySet(),
    val dislikedVideoIds: Set<String> = emptySet(),
    val savedVideoIds: Set<String> = emptySet(),
    val favoriteVideoIds: Set<String> = emptySet(),
    val subscribedChannelIds: Set<String> = SampleDataSource.defaultSubscribedChannelIds,
    val watchHistory: List<WatchHistoryEntry> = emptyList(),
    val searchHistory: List<SearchHistory> = emptyList(),
    val user: User = SampleDataSource.defaultUser,
    val isDarkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val errorMessage: String? = null
) {
    val allVideos: List<Video>
        get() = videos + shorts

    val filteredHomeVideos: List<Video>
        get() = if (selectedCategory == VideoCategories.ALL) {
            videos
        } else {
            videos.filter { it.category == selectedCategory }
        }

    val filteredSearchResults: List<Video>
        get() {
            val q = searchQuery.trim().lowercase()
            return allVideos.filter { video ->
                val matchesCategory = searchCategory == VideoCategories.ALL || video.category == searchCategory
                if (!matchesCategory) return@filter false
                if (q.isEmpty()) return@filter true
                val channelName = channels.find { it.id == video.channelId }?.name.orEmpty().lowercase()
                video.title.lowercase().contains(q) ||
                    video.description.lowercase().contains(q) ||
                    channelName.contains(q) ||
                    video.category.lowercase().contains(q)
            }
        }

    val filteredShorts: List<Video>
        get() {
            val q = shortsQuery.trim().lowercase()
            if (q.isEmpty()) return shorts
            return shorts.filter { item ->
                val channelName = channels.find { it.id == item.channelId }?.name.orEmpty().lowercase()
                item.title.lowercase().contains(q) || channelName.contains(q) || item.category.lowercase().contains(q)
            }
        }

    val subscribedChannels: List<Channel>
        get() = channels.filter { subscribedChannelIds.contains(it.id) }

    fun channelFor(channelId: String): Channel? = channels.find { it.id == channelId }

    fun videoFor(videoId: String): Video? = allVideos.find { it.id == videoId }

    fun commentsFor(videoId: String): List<Comment> =
        (userComments + seedComments).filter { it.videoId == videoId }

    fun recommendedVideos(currentVideoId: String): List<Video> {
        val current = videoFor(currentVideoId)
        return videos
            .filter { it.id != currentVideoId }
            .sortedByDescending { if (current != null && it.category == current.category) 1 else 0 }
            .take(8)
    }

    fun latestVideoForChannel(channelId: String): Video? =
        videos.firstOrNull { it.channelId == channelId } ?: shorts.firstOrNull { it.channelId == channelId }

    fun effectiveLikeCount(video: Video): Int =
        video.likeCount + if (likedVideoIds.contains(video.id)) 1 else 0

    fun effectiveSubscriberCount(channel: Channel): Long {
        val initiallySubscribed = SampleDataSource.defaultSubscribedChannelIds.contains(channel.id)
        val currentlySubscribed = subscribedChannelIds.contains(channel.id)
        return when {
            !initiallySubscribed && currentlySubscribed -> channel.subscriberCount + 1
            initiallySubscribed && !currentlySubscribed -> (channel.subscriberCount - 1).coerceAtLeast(0)
            else -> channel.subscriberCount
        }
    }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = YouTubeRepository(LocalPreferencesDataStore(application.applicationContext))

    private val _uiState = MutableStateFlow(
        MainUiState(
            isLoading = true,
            videos = repository.getVideos(),
            shorts = repository.getShorts(),
            channels = repository.getChannels(),
            seedComments = repository.getSeedComments(),
            notifications = repository.getNotifications(),
            suggestedKeywords = repository.getSuggestedKeywords()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching {
                repository.persistedState.collect { persisted ->
                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            likedVideoIds = persisted.likedVideoIds,
                            dislikedVideoIds = persisted.dislikedVideoIds,
                            savedVideoIds = persisted.savedVideoIds,
                            favoriteVideoIds = persisted.favoriteVideoIds,
                            subscribedChannelIds = persisted.subscribedChannelIds,
                            watchHistory = persisted.watchHistory,
                            searchHistory = persisted.searchHistory,
                            userComments = persisted.userComments,
                            user = persisted.user,
                            isDarkMode = persisted.isDarkMode,
                            notificationsEnabled = persisted.notificationsEnabled,
                            errorMessage = null
                        )
                    }
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = throwable.localizedMessage)
                }
            }
        }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectSearchCategory(category: String) {
        _uiState.update { it.copy(searchCategory = category) }
    }

    fun updateShortsQuery(query: String) {
        _uiState.update { it.copy(shortsQuery = query) }
    }

    fun commitSearchKeyword(rawKeyword: String) {
        val keyword = rawKeyword.trim()
        if (keyword.isEmpty()) return
        val updated = listOf(
            SearchHistory(
                id = UUID.randomUUID().toString(),
                keyword = keyword,
                createdAt = System.currentTimeMillis()
            )
        ) + _uiState.value.searchHistory.filterNot { it.keyword.equals(keyword, ignoreCase = true) }

        _uiState.update { it.copy(searchQuery = keyword, searchHistory = updated.take(15)) }
        viewModelScope.launch { repository.saveSearchHistory(updated.take(15)) }
    }

    fun removeSearchHistoryItem(id: String) {
        val updated = _uiState.value.searchHistory.filterNot { it.id == id }
        _uiState.update { it.copy(searchHistory = updated) }
        viewModelScope.launch { repository.saveSearchHistory(updated) }
    }

    fun clearSearchHistory() {
        _uiState.update { it.copy(searchHistory = emptyList()) }
        viewModelScope.launch { repository.saveSearchHistory(emptyList()) }
    }

    fun recordVideoWatch(videoId: String) {
        val updated = listOf(WatchHistoryEntry(videoId, System.currentTimeMillis())) +
            _uiState.value.watchHistory.filterNot { it.videoId == videoId }
        val trimmed = updated.take(50)
        _uiState.update { it.copy(watchHistory = trimmed) }
        viewModelScope.launch { repository.saveWatchHistory(trimmed) }
    }

    fun clearWatchHistory() {
        _uiState.update { it.copy(watchHistory = emptyList()) }
        viewModelScope.launch { repository.saveWatchHistory(emptyList()) }
    }

    fun removeFromWatchHistory(videoId: String) {
        val updated = _uiState.value.watchHistory.filterNot { it.videoId == videoId }
        _uiState.update { it.copy(watchHistory = updated) }
        viewModelScope.launch { repository.saveWatchHistory(updated) }
    }

    fun toggleLike(videoId: String): Boolean {
        val current = _uiState.value
        val wasLiked = current.likedVideoIds.contains(videoId)
        val newLiked = if (wasLiked) current.likedVideoIds - videoId else current.likedVideoIds + videoId
        val newDisliked = current.dislikedVideoIds - videoId
        _uiState.update { it.copy(likedVideoIds = newLiked, dislikedVideoIds = newDisliked) }
        viewModelScope.launch { repository.saveLikedDisliked(newLiked, newDisliked) }
        return !wasLiked
    }

    fun toggleDislike(videoId: String): Boolean {
        val current = _uiState.value
        val wasDisliked = current.dislikedVideoIds.contains(videoId)
        val newDisliked = if (wasDisliked) current.dislikedVideoIds - videoId else current.dislikedVideoIds + videoId
        val newLiked = current.likedVideoIds - videoId
        _uiState.update { it.copy(likedVideoIds = newLiked, dislikedVideoIds = newDisliked) }
        viewModelScope.launch { repository.saveLikedDisliked(newLiked, newDisliked) }
        return !wasDisliked
    }

    fun toggleSaved(videoId: String): Boolean {
        val current = _uiState.value
        val wasSaved = current.savedVideoIds.contains(videoId)
        val updated = if (wasSaved) current.savedVideoIds - videoId else current.savedVideoIds + videoId
        _uiState.update { it.copy(savedVideoIds = updated) }
        viewModelScope.launch { repository.saveSavedIds(updated) }
        return !wasSaved
    }

    fun toggleFavorite(videoId: String): Boolean {
        val current = _uiState.value
        val wasFav = current.favoriteVideoIds.contains(videoId)
        val updated = if (wasFav) current.favoriteVideoIds - videoId else current.favoriteVideoIds + videoId
        _uiState.update { it.copy(favoriteVideoIds = updated) }
        viewModelScope.launch { repository.saveFavoriteIds(updated) }
        return !wasFav
    }

    fun toggleSubscription(channelId: String): Boolean {
        val current = _uiState.value
        val wasSubscribed = current.subscribedChannelIds.contains(channelId)
        val updated = if (wasSubscribed) {
            current.subscribedChannelIds - channelId
        } else {
            current.subscribedChannelIds + channelId
        }
        _uiState.update { it.copy(subscribedChannelIds = updated) }
        viewModelScope.launch { repository.saveSubscribedChannelIds(updated) }
        return !wasSubscribed
    }

    fun addComment(videoId: String, rawContent: String): Boolean {
        val content = rawContent.trim()
        if (content.isEmpty()) return false
        val newComment = Comment(
            id = UUID.randomUUID().toString(),
            videoId = videoId,
            username = _uiState.value.user.name,
            content = content,
            createdAt = "Vừa xong",
            likes = 0
        )
        val updated = listOf(newComment) + _uiState.value.userComments
        _uiState.update { it.copy(userComments = updated) }
        viewModelScope.launch { repository.saveUserComments(updated) }
        return true
    }

    fun updateUserProfile(name: String, email: String): Boolean {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        if (cleanName.isEmpty() || !cleanEmail.contains("@")) return false
        _uiState.update {
            it.copy(user = it.user.copy(name = cleanName, email = cleanEmail))
        }
        viewModelScope.launch { repository.saveUserProfile(cleanName, cleanEmail) }
        return true
    }

    fun setDarkMode(enabled: Boolean) {
        _uiState.update { it.copy(isDarkMode = enabled) }
        viewModelScope.launch { repository.saveDarkMode(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(notificationsEnabled = enabled) }
        viewModelScope.launch { repository.saveNotificationsEnabled(enabled) }
    }
}
