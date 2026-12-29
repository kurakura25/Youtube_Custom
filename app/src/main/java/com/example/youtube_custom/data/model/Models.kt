package com.example.youtube_custom.data.model

data class Video(
    val id: String,
    val title: String,
    val description: String,
    val thumbnail: String,
    val videoUrl: String,
    val duration: String,
    val durationSeconds: Int,
    val views: Long,
    val uploadDate: String,
    val category: String,
    val channelId: String,
    val likeCount: Int = 0,
    val isShort: Boolean = false,
    val accentStartHex: Long = 0xFF1F2937,
    val accentEndHex: Long = 0xFF0F172A,
    val tagCode: String = "video"
)

data class Channel(
    val id: String,
    val name: String,
    val avatar: String,
    val subscriberCount: Long,
    val description: String,
    val handle: String = "",
    val badgeColorHex: Long = 0xFFE52D27
)

data class Comment(
    val id: String,
    val videoId: String,
    val username: String,
    val content: String,
    val createdAt: String,
    val likes: Int = 0
)

data class User(
    val id: String,
    val name: String,
    val email: String,
    val avatar: String
)

data class SearchHistory(
    val id: String,
    val keyword: String,
    val createdAt: Long
)

data class WatchHistoryEntry(
    val videoId: String,
    val watchedAt: Long
)

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val videoId: String
)

object VideoCategories {
    const val ALL = "Tất cả"
    const val MUSIC = "Âm nhạc"
    const val GAMING = "Gaming"
    const val NEWS = "Tin tức"
    const val STUDY = "Học tập"
    const val TECH = "Công nghệ"
    const val ENTERTAINMENT = "Giải trí"

    val items = listOf(ALL, MUSIC, GAMING, NEWS, STUDY, TECH, ENTERTAINMENT)
}
