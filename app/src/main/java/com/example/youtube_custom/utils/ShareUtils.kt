package com.example.youtube_custom.utils

import android.content.Context
import android.content.Intent
import com.example.youtube_custom.data.model.Video

object ShareUtils {
    fun shareVideo(context: Context, video: Video, channelName: String) {
        val shareText = buildString {
            append(video.title)
            append("\n")
            append("Kênh: $channelName")
            append("\n")
            append("Đang xem trên YouTube Custom")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, video.title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(intent, "Chia sẻ video qua")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
