package com.example.data.model

/**
 * Filter action executed when a confirmed unsafe scene exceeds the high threshold (>= 0.85)
 * for at least 1 continuous second.
 *
 * Default = BLACKOUT.
 */
enum class FilterMode(
    val label: String,
    val shortLabel: String,
    val description: String,
) {
    BLACKOUT(
        label = "Blackout Mode",
        shortLabel = "Blackout",
        description = "Movie keeps playing silently behind a 100% pure black screen until the scene ends.",
    ),
    BLUR(
        label = "Blur Mode",
        shortLabel = "Blur",
        description = "Movie keeps playing silently behind a 100% heavy blur until the scene ends.",
    ),
    SKIP(
        label = "Auto Skip Mode",
        shortLabel = "Auto Skip",
        description = "Auto-skips forward 10s / 15s / 30s when an explicit scene is confirmed.",
    ),
}

/**
 * Sort options for the main wide-banner video list.
 */
enum class VideoSortOption(val label: String) {
    NAME("Name"),
    DATE("Date"),
    SIZE("Size"),
    DURATION("Duration"),
}

/**
 * Video aspect ratio modes in player controls. Default MUST be FIT (never Stretch).
 */
enum class VideoAspectRatio(
    val label: String,
    val shortLabel: String,
) {
    FIT("Fit to Screen", "FIT"),
    FILL("Crop to Fill", "FILL"),
    STRETCH("Stretch", "STR"),
    RATIO_16_9("16:9", "16:9"),
    RATIO_4_3("4:3", "4:3");

    fun next(): VideoAspectRatio {
        val values = entries
        return values[(ordinal + 1) % values.size]
    }
}

/**
 * Identifies which content detector triggered the active filter overlay.
 */
enum class TriggerReason(val label: String) {
    NONE("Clean"),
    ADULT("Adult Scene"),
    VIOLENCE("Violence Scene"),
    BOTH("Adult & Violence Scene"),
}

/**
 * Audio behavior whenever an unsafe scene is detected in Auto-Skip mode.
 * Note: Blackout Mode and Blur Mode ALWAYS fully mute audio until the scene clears.
 */
enum class AudioFilterMode(
    val label: String,
    val shortLabel: String,
    val description: String,
) {
    MUTE(
        label = "Mute Audio",
        shortLabel = "Mute",
        description = "Silences video audio completely during unsafe scenes.",
    ),
    BEEP(
        label = "Beep Sound",
        shortLabel = "Beep",
        description = "Mutes video audio and plays a subtle alert beep tone.",
    ),
    CONTINUE(
        label = "Continue Audio",
        shortLabel = "Audio On",
        description = "Used only in Auto Skip mode if you want sound kept on.",
    ),
}

/**
 * Persisted offline user preferences for Halal Player.
 * Strict defaults: Blackout Mode, 0.85+ threshold to prevent false triggers.
 */
data class SafeWatchSettings(
    val safeModeEnabled: Boolean = true,
    val blockAdultScenes: Boolean = true,
    val blockViolenceScenes: Boolean = true,
    val filterMode: FilterMode = FilterMode.BLACKOUT,
    val adultThreshold: Float = 0.85f,
    val violenceThreshold: Float = 0.85f,
    val skipDurationSeconds: Int = 10,
    val audioFilterMode: AudioFilterMode = AudioFilterMode.MUTE,
    val showLiveHud: Boolean = false,
    val defaultAspectRatio: VideoAspectRatio = VideoAspectRatio.FIT,
)

/**
 * Dual-model detection result emitted silently in background every 500ms.
 */
data class DetectionResult(
    val adultScore: Float?,
    val violenceScore: Float,
    val adultThreshold: Float,
    val violenceThreshold: Float,
    val isAdultUnsafe: Boolean,
    val isViolenceUnsafe: Boolean,
    val triggerReason: TriggerReason,
    val adultModelMissing: Boolean,
    val scanLatencyMs: Long,
    val adultEngineLabel: String,
    val violenceEngineLabel: String,
    val timestampMs: Long,
) {
    val isUnsafe: Boolean
        get() = triggerReason != TriggerReason.NONE

    val displayScore: Float
        get() = maxOf(adultScore ?: 0f, violenceScore)
}

/**
 * Records a position on the video timeline where the filter triggered.
 */
data class SceneAlertMarker(
    val positionMs: Long,
    val reason: TriggerReason,
    val score: Float,
    val modeUsed: FilterMode,
)

/**
 * Device video discovered by MediaStore auto-scanner.
 */
data class LocalVideoItem(
    val uri: String,
    val displayName: String,
    val folderName: String,
    val formatLabel: String,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val dateAddedSec: Long,
)

/**
 * Folder chip summary for folder filtering.
 */
data class VideoFolderSummary(
    val name: String,
    val count: Int,
)

/**
 * Preset demo video entry so users can test Halal Player immediately.
 */
object DemoVideoSpec {
    const val DEMO_URI = "halalplayer://demo/filter-test-reel"
    const val DEMO_TITLE = "Halal Player Filter Test Reel"
    const val DEMO_DURATION_MS = 60_000L
    const val DEMO_FORMAT = "DEMO"
}
