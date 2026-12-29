package com.example.youtube_custom.data.repository

import com.example.youtube_custom.data.local.LocalPreferencesDataStore
import com.example.youtube_custom.data.local.PersistedAppState
import com.example.youtube_custom.data.model.AppNotification
import com.example.youtube_custom.data.model.Channel
import com.example.youtube_custom.data.model.Comment
import com.example.youtube_custom.data.model.SearchHistory
import com.example.youtube_custom.data.model.Video
import com.example.youtube_custom.data.model.WatchHistoryEntry
import kotlinx.coroutines.flow.Flow

class YouTubeRepository(private val dataStore: LocalPreferencesDataStore) {

    val persistedState: Flow<PersistedAppState> = dataStore.stateFlow

    fun getVideos(): List<Video> = SampleDataSource.videos

    fun getShorts(): List<Video> = SampleDataSource.shorts

    fun getAllVideos(): List<Video> = SampleDataSource.getAllVideos()

    fun getVideoById(videoId: String): Video? =
        SampleDataSource.getAllVideos().find { it.id == videoId }

    fun getChannels(): List<Channel> = SampleDataSource.channels

    fun getChannelById(channelId: String): Channel? =
        SampleDataSource.getChannelById(channelId)

    fun getSeedComments(): List<Comment> = SampleDataSource.comments

    fun getSuggestedKeywords(): List<String> = SampleDataSource.suggestedKeywords

    fun getNotifications(): List<AppNotification> = SampleDataSource.notifications

    suspend fun saveLikedDisliked(liked: Set<String>, disliked: Set<String>) =
        dataStore.saveLikedDisliked(liked, disliked)

    suspend fun saveSavedIds(ids: Set<String>) = dataStore.saveSavedIds(ids)

    suspend fun saveFavoriteIds(ids: Set<String>) = dataStore.saveFavoriteIds(ids)

    suspend fun saveSubscribedChannelIds(ids: Set<String>) =
        dataStore.saveSubscribedChannelIds(ids)

    suspend fun saveWatchHistory(entries: List<WatchHistoryEntry>) =
        dataStore.saveWatchHistory(entries)

    suspend fun saveSearchHistory(items: List<SearchHistory>) =
        dataStore.saveSearchHistory(items)

    suspend fun saveUserComments(comments: List<Comment>) =
        dataStore.saveUserComments(comments)

    suspend fun saveUserProfile(name: String, email: String) =
        dataStore.saveUserProfile(name, email)

    suspend fun saveDarkMode(enabled: Boolean) = dataStore.saveDarkMode(enabled)

    suspend fun saveNotificationsEnabled(enabled: Boolean) =
        dataStore.saveNotificationsEnabled(enabled)
}
