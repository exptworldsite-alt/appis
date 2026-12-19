package com.example.data.repository

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.local.RecentVideoDao
import com.example.data.local.RecentVideoEntity
import com.example.data.model.DemoVideoSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

data class PickedVideoMeta(
    val uri: String,
    val displayName: String,
    val formatLabel: String,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val isDemo: Boolean = false,
)

class VideoHistoryRepository(
    private val context: Context,
    private val dao: RecentVideoDao,
) {
    val recentVideos: Flow<List<RecentVideoEntity>> = dao.observeAll()

    suspend fun getByUri(uri: String): RecentVideoEntity? = dao.getByUri(uri)

    suspend fun saveProgress(
        meta: PickedVideoMeta,
        positionMs: Long,
        scenesFiltered: Int,
    ) {
        val entity = RecentVideoEntity(
            uri = meta.uri,
            displayName = meta.displayName,
            formatLabel = meta.formatLabel,
            durationMs = meta.durationMs,
            lastPositionMs = positionMs.coerceAtLeast(0L),
            scenesFiltered = scenesFiltered,
            fileSizeBytes = meta.fileSizeBytes,
            lastPlayedAt = System.currentTimeMillis(),
            isDemo = meta.isDemo,
        )
        dao.upsert(entity)
    }

    suspend fun deleteByUri(uri: String) = dao.deleteByUri(uri)

    suspend fun clearAll() = dao.clearAll()

    /**
     * Reads video display name, format, size, and duration strictly on-device
     * through Android ContentResolver / MediaMetadataRetriever.
     */
    suspend fun resolveVideoMeta(uri: Uri): PickedVideoMeta = withContext(Dispatchers.IO) {
        if (uri.toString() == DemoVideoSpec.DEMO_URI) {
            return@withContext PickedVideoMeta(
                uri = DemoVideoSpec.DEMO_URI,
                displayName = DemoVideoSpec.DEMO_TITLE,
                formatLabel = DemoVideoSpec.DEMO_FORMAT,
                durationMs = DemoVideoSpec.DEMO_DURATION_MS,
                fileSizeBytes = 0L,
                isDemo = true,
            )
        }

        var name = uri.lastPathSegment?.substringAfterLast('/') ?: "Local Video"
        var sizeBytes = 0L

        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                        name = cursor.getString(nameIdx)
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        sizeBytes = cursor.getLong(sizeIdx)
                    }
                }
            }
        }

        var durationMs = 0L
        val retriever = MediaMetadataRetriever()
        runCatching {
            retriever.setDataSource(context, uri)
            durationMs = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_DURATION
            )?.toLongOrNull() ?: 0L
        }
        runCatching { retriever.release() }

        val extension = name.substringAfterLast('.', "").uppercase()
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
        val formatLabel = when {
            extension in setOf("MP4", "MKV", "WEBM", "MOV", "AVI") -> extension
            mime.contains("matroska") -> "MKV"
            mime.contains("webm") -> "WEBM"
            mime.contains("mp4") -> "MP4"
            else -> "VIDEO"
        }

        PickedVideoMeta(
            uri = uri.toString(),
            displayName = name,
            formatLabel = formatLabel,
            durationMs = durationMs,
            fileSizeBytes = sizeBytes,
            isDemo = false,
        )
    }
}
