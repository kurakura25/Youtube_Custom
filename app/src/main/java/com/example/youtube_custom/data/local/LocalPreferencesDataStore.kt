package com.example.youtube_custom.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.youtube_custom.data.model.Comment
import com.example.youtube_custom.data.model.SearchHistory
import com.example.youtube_custom.data.model.User
import com.example.youtube_custom.data.model.WatchHistoryEntry
import com.example.youtube_custom.data.repository.SampleDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.youtubeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "youtube_custom_preferences"
)

data class PersistedAppState(
    val likedVideoIds: Set<String> = emptySet(),
    val dislikedVideoIds: Set<String> = emptySet(),
    val savedVideoIds: Set<String> = setOf("v02", "v05"),
    val favoriteVideoIds: Set<String> = setOf("v01", "v06"),
    val subscribedChannelIds: Set<String> = SampleDataSource.defaultSubscribedChannelIds,
    val watchHistory: List<WatchHistoryEntry> = listOf(
        WatchHistoryEntry("v01", System.currentTimeMillis() - 3_600_000L),
        WatchHistoryEntry("v02", System.currentTimeMillis() - 7_200_000L)
    ),
    val searchHistory: List<SearchHistory> = listOf(
        SearchHistory("sh_1", "Jetpack Compose", System.currentTimeMillis() - 10_000_000L),
        SearchHistory("sh_2", "Nhạc Lofi Sài Gòn", System.currentTimeMillis() - 20_000_000L)
    ),
    val userComments: List<Comment> = emptyList(),
    val user: User = SampleDataSource.defaultUser,
    val isDarkMode: Boolean = false,
    val notificationsEnabled: Boolean = true
)

class LocalPreferencesDataStore(private val context: Context) {

    private object Keys {
        val LIKED_IDS = stringSetPreferencesKey("liked_video_ids")
        val DISLIKED_IDS = stringSetPreferencesKey("disliked_video_ids")
        val SAVED_IDS = stringSetPreferencesKey("saved_video_ids")
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_video_ids")
        val SUBSCRIBED_IDS = stringSetPreferencesKey("subscribed_channel_ids")
        val SUBS_INITIALIZED = booleanPreferencesKey("subs_initialized")
        val WATCH_HISTORY = stringPreferencesKey("watch_history_json")
        val SEARCH_HISTORY = stringPreferencesKey("search_history_json")
        val USER_COMMENTS = stringPreferencesKey("user_comments_json")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    }

    val stateFlow: Flow<PersistedAppState> = context.youtubeDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val initializedSubs = prefs[Keys.SUBS_INITIALIZED] ?: false
            val defaultState = PersistedAppState()

            PersistedAppState(
                likedVideoIds = prefs[Keys.LIKED_IDS] ?: defaultState.likedVideoIds,
                dislikedVideoIds = prefs[Keys.DISLIKED_IDS] ?: defaultState.dislikedVideoIds,
                savedVideoIds = prefs[Keys.SAVED_IDS] ?: defaultState.savedVideoIds,
                favoriteVideoIds = prefs[Keys.FAVORITE_IDS] ?: defaultState.favoriteVideoIds,
                subscribedChannelIds = if (initializedSubs) {
                    prefs[Keys.SUBSCRIBED_IDS] ?: emptySet()
                } else {
                    SampleDataSource.defaultSubscribedChannelIds
                },
                watchHistory = prefs[Keys.WATCH_HISTORY]?.let(::parseWatchHistory)
                    ?: defaultState.watchHistory,
                searchHistory = prefs[Keys.SEARCH_HISTORY]?.let(::parseSearchHistory)
                    ?: defaultState.searchHistory,
                userComments = prefs[Keys.USER_COMMENTS]?.let(::parseComments)
                    ?: emptyList(),
                user = User(
                    id = SampleDataSource.defaultUser.id,
                    name = prefs[Keys.USER_NAME] ?: SampleDataSource.defaultUser.name,
                    email = prefs[Keys.USER_EMAIL] ?: SampleDataSource.defaultUser.email,
                    avatar = SampleDataSource.defaultUser.avatar
                ),
                isDarkMode = prefs[Keys.DARK_MODE] ?: false,
                notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
            )
        }

    suspend fun saveLikedDisliked(liked: Set<String>, disliked: Set<String>) {
        context.youtubeDataStore.edit { prefs ->
            prefs[Keys.LIKED_IDS] = liked
            prefs[Keys.DISLIKED_IDS] = disliked
        }
    }

    suspend fun saveSavedIds(ids: Set<String>) {
        context.youtubeDataStore.edit { prefs ->
            prefs[Keys.SAVED_IDS] = ids
        }
    }

    suspend fun saveFavoriteIds(ids: Set<String>) {
        context.youtubeDataStore.edit { prefs ->
            prefs[Keys.FAVORITE_IDS] = ids
        }
    }

    suspend fun saveSubscribedChannelIds(ids: Set<String>) {
        context.youtubeDataStore.edit { prefs ->
            prefs[Keys.SUBS_INITIALIZED] = true
            prefs[Keys.SUBSCRIBED_IDS] = ids
        }
    }

    suspend fun saveWatchHistory(entries: List<WatchHistoryEntry>) {
        val array = JSONArray()
        entries.take(50).forEach { entry ->
            array.put(JSONObject().apply {
                put("videoId", entry.videoId)
                put("watchedAt", entry.watchedAt)
            })
        }
        context.youtubeDataStore.edit { prefs ->
            prefs[Keys.WATCH_HISTORY] = array.toString()
        }
    }

    suspend fun saveSearchHistory(items: List<SearchHistory>) {
        val array = JSONArray()
        items.take(20).forEach { item ->
            array.put(JSONObject().apply {
                put("id", item.id)
                put("keyword", item.keyword)
                put("createdAt", item.createdAt)
            })
        }
        context.youtubeDataStore.edit { prefs ->
            prefs[Keys.SEARCH_HISTORY] = array.toString()
        }
    }

    suspend fun saveUserComments(comments: List<Comment>) {
        val array = JSONArray()
        comments.forEach { comment ->
            array.put(JSONObject().apply {
                put("id", comment.id)
                put("videoId", comment.videoId)
                put("username", comment.username)
                put("content", comment.content)
                put("createdAt", comment.createdAt)
                put("likes", comment.likes)
            })
        }
        context.youtubeDataStore.edit { prefs ->
            prefs[Keys.USER_COMMENTS] = array.toString()
        }
    }

    suspend fun saveUserProfile(name: String, email: String) {
        context.youtubeDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name
            prefs[Keys.USER_EMAIL] = email
        }
    }

    suspend fun saveDarkMode(enabled: Boolean) {
        context.youtubeDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun saveNotificationsEnabled(enabled: Boolean) {
        context.youtubeDataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    private fun parseWatchHistory(json: String): List<WatchHistoryEntry> {
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(WatchHistoryEntry(obj.getString("videoId"), obj.getLong("watchedAt")))
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun parseSearchHistory(json: String): List<SearchHistory> {
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        SearchHistory(
                            id = obj.getString("id"),
                            keyword = obj.getString("keyword"),
                            createdAt = obj.getLong("createdAt")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun parseComments(json: String): List<Comment> {
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        Comment(
                            id = obj.getString("id"),
                            videoId = obj.getString("videoId"),
                            username = obj.getString("username"),
                            content = obj.getString("content"),
                            createdAt = obj.getString("createdAt"),
                            likes = obj.optInt("likes", 0)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
