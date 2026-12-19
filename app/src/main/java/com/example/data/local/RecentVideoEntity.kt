package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Strictly device-local watch history record for picked videos.
 * No URIs or metadata ever leave the device.
 */
@Entity(tableName = "recent_videos")
data class RecentVideoEntity(
    @PrimaryKey val uri: String,
    val displayName: String,
    val formatLabel: String,
    val durationMs: Long,
    val lastPositionMs: Long,
    val scenesFiltered: Int,
    val fileSizeBytes: Long,
    val lastPlayedAt: Long = System.currentTimeMillis(),
    val isDemo: Boolean = false,
)
