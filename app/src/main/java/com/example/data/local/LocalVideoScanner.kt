package com.example.data.local

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.LruCache
import android.util.Size
import com.example.data.model.LocalVideoItem
import com.example.data.model.VideoFolderSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Auto-scans device storage for all video files and folders using Android MediaStore
 * (like MX Player) with an in-memory LRU thumbnail cache. Strictly offline.
 */
class LocalVideoScanner(private val context: Context) {

    private val thumbnailCache = object : LruCache<String, Bitmap>(64) {}

    suspend fun scanAllVideos(): List<LocalVideoItem> = withContext(Dispatchers.IO) {
        val result = mutableListOf<LocalVideoItem>()
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Video.Media.MIME_TYPE,
        )

        val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC"

        runCatching {
            context.contentResolver.query(
                collection,
                projection,
                null,
                null,
                sortOrder,
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
                val bucketCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val uri = ContentUris.withAppendedId(collection, id)
                    val name = cursor.getString(nameCol) ?: "Video_$id"
                    val duration = cursor.getLong(durCol).coerceAtLeast(0L)
                    val size = cursor.getLong(sizeCol).coerceAtLeast(0L)
                    val dateAdded = cursor.getLong(dateCol).coerceAtLeast(0L)
                    val folder = cursor.getString(bucketCol)?.takeIf { it.isNotBlank() } ?: "Phone Storage"
                    val mime = cursor.getString(mimeCol).orEmpty()
                    val ext = name.substringAfterLast('.', "").uppercase()
                    val format = when {
                        ext in setOf("MP4", "MKV", "WEBM", "MOV", "AVI", "3GP") -> ext
                        mime.contains("matroska") -> "MKV"
                        mime.contains("webm") -> "WEBM"
                        mime.contains("mp4") -> "MP4"
                        else -> "VIDEO"
                    }

                    result.add(
                        LocalVideoItem(
                            uri = uri.toString(),
                            displayName = name,
                            folderName = folder,
                            formatLabel = format,
                            durationMs = duration,
                            fileSizeBytes = size,
                            dateAddedSec = dateAdded,
                        )
                    )
                }
            }
        }

        result
    }

    fun buildFolders(videos: List<LocalVideoItem>): List<VideoFolderSummary> {
        if (videos.isEmpty()) return emptyList()
        val grouped = videos.groupingBy { it.folderName }.eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { VideoFolderSummary(name = it.key, count = it.value) }
        return listOf(VideoFolderSummary(name = ALL_FOLDERS, count = videos.size)) + grouped
    }

    suspend fun loadThumbnail(uriString: String): Bitmap? = withContext(Dispatchers.IO) {
        thumbnailCache.get(uriString)?.let { return@withContext it }
        val uri = Uri.parse(uriString)
        val bitmap = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                context.contentResolver.loadThumbnail(uri, Size(320, 180), null)
            } else {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(context, uri)
                    retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                } finally {
                    runCatching { retriever.release() }
                }
            }
        }.getOrNull()

        if (bitmap != null) {
            thumbnailCache.put(uriString, bitmap)
        }
        bitmap
    }

    companion object {
        const val ALL_FOLDERS = "All Videos"
    }
}
