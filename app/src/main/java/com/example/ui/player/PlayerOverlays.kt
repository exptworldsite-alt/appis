package com.example.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AudioFilterMode
import com.example.data.model.FilterMode
import com.example.data.model.SafeWatchSettings
import com.example.data.model.TriggerReason
import com.example.engine.ContentFilterEngine
import com.example.ui.components.formatDuration
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.liquidBounceClick
import com.example.ui.theme.liquidGlass
import java.util.Locale

/**
 * Top floating monochrome Liquid Glass banner shown ONLY in Auto Skip Mode.
 * Displays "Adult Scene Detected" / "Violence Scene Detected" with [Skip 10s] [Skip 15s] [Skip 30s].
 */
@Composable
fun UnsafeSceneSkipBanner(
    visible: Boolean,
    reason: TriggerReason,
    onSkipSeconds: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = when (reason) {
        TriggerReason.VIOLENCE -> "Violence Scene Detected"
        TriggerReason.BOTH -> "Adult & Violence Scene Detected"
        else -> "Adult Scene Detected"
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { -it },
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        ) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(
                    shape = RoundedCornerShape(24.dp),
                    tint = Color(0xFF141416),
                    fillAlpha = 0.78f,
                    accentBorder = Color.White.copy(alpha = 0.65f),
                    borderWidth = 1.2.dp,
                    elevation = 16.dp,
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (reason == TriggerReason.VIOLENCE) {
                            Icons.Filled.WarningAmber
                        } else {
                            Icons.Filled.Shield
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                )
            }

            SkipDurationButtonRow(onSkipSeconds = onSkipSeconds)
        }
    }
}

/**
 * Full-screen protection overlay for BLACKOUT and BLUR modes.
 * - BLACKOUT: 100% pure black screen, shows ONLY "Scene Hidden - Blackout Active" + [Skip 10s] [Skip 15s] [Skip 30s].
 * - BLUR: Heavy dark-frosted veil over 72dp blurred video, shows ONLY "Scene Hidden - Blur Active" + [Skip 10s] [Skip 15s] [Skip 30s].
 * Movie keeps playing silently in background until the scene clears or user taps Skip.
 */
@Composable
fun UnsafeSceneOverlay(
    visible: Boolean,
    filterMode: FilterMode,
    onSkipSeconds: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (filterMode == FilterMode.SKIP) return

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxSize(),
    ) {
        val isBlackout = filterMode == FilterMode.BLACKOUT
        val label = if (isBlackout) {
            "Scene Hidden - Blackout Active"
        } else {
            "Scene Hidden - Blur Active"
        }
        val scrimColor = if (isBlackout) {
            Color.Black // 100% pure black, nothing visible
        } else {
            Color(0xFF0A0A0C).copy(alpha = 0.62f) // Frosted veil on top of 72dp heavy blur so nothing is visible
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimColor),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(horizontal = 24.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("unsafe_scene_active_label"),
                )

                SkipDurationButtonRow(onSkipSeconds = onSkipSeconds)
            }
        }
    }
}

@Composable
private fun SkipDurationButtonRow(
    onSkipSeconds: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        listOf(10, 15, 30).forEach { seconds ->
            LiquidGlassPillButton(
                onClick = { onSkipSeconds(seconds) },
                shape = RoundedCornerShape(14.dp),
                tint = Color(0xFF202022),
                fillAlpha = 0.72f,
                accentBorder = Color.White.copy(alpha = 0.65f),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("banner_skip_${seconds}s"),
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Skip ${seconds}s",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Floating monochrome Liquid Glass horizontal swipe seek preview pill.
 */
@Composable
fun SeekPreviewGlassPill(
    visible: Boolean,
    targetPositionMs: Long,
    durationMs: Long,
    deltaMs: Long,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(initialScale = 0.88f) + fadeIn(),
        exit = scaleOut(targetScale = 0.92f) + fadeOut(),
        modifier = modifier,
    ) {
        val sign = if (deltaMs >= 0L) "+" else "-"
        val deltaSec = kotlin.math.abs(deltaMs / 1000L)
        Row(
            modifier = Modifier
                .liquidGlass(
                    shape = RoundedCornerShape(20.dp),
                    tint = Color(0xFF141416),
                    fillAlpha = 0.78f,
                    accentBorder = Color.White.copy(alpha = 0.55f),
                    elevation = 16.dp,
                )
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (deltaMs >= 0L) {
                    Icons.Filled.FastForward
                } else {
                    Icons.Filled.FastRewind
                },
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${formatDuration(targetPositionMs)} / ${formatDuration(durationMs)}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
                Text(
                    text = "$sign${deltaSec}s",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
            }
        }
    }
}

/**
 * Floating monochrome Liquid Glass double-tap ripple pill (`-10s` / `+10s`).
 */
@Composable
fun DoubleTapRippleBadge(
    text: String,
    isForward: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .liquidGlass(
                shape = CircleShape,
                tint = Color(0xFF18181A),
                fillAlpha = 0.72f,
                accentBorder = Color.White.copy(alpha = 0.65f),
                elevation = 14.dp,
            )
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = if (isForward) Icons.Filled.FastForward else Icons.Filled.FastRewind,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(26.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
        )
    }
}

/**
 * Floating vertical monochrome Liquid Glass meter for Brightness (left) or Volume (right).
 */
@Composable
fun GestureMeterOverlay(
    isBrightness: Boolean,
    fraction: Float,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .liquidGlass(
                shape = RoundedCornerShape(22.dp),
                tint = Color(0xFF141416),
                fillAlpha = 0.76f,
                elevation = 14.dp,
            )
            .padding(horizontal = 14.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = if (isBrightness) {
                Icons.Filled.BrightnessHigh
            } else {
                Icons.AutoMirrored.Filled.VolumeUp
            },
            contentDescription = if (isBrightness) "Brightness" else "Volume",
            tint = Color.White,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .width(5.dp)
                .height(94.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.20f)),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "${(fraction.coerceIn(0f, 1f) * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
        )
    }
}

/**
 * Live monochrome Liquid Glass filter sheet inside the player.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerFilterSheet(
    settings: SafeWatchSettings,
    onToggleSafeMode: () -> Unit,
    onToggleBlockAdult: (Boolean) -> Unit,
    onToggleBlockViolence: (Boolean) -> Unit,
    onSelectFilterMode: (FilterMode) -> Unit,
    onAdultThresholdChange: (Float) -> Unit,
    onViolenceThresholdChange: (Float) -> Unit,
    onSelectSkipDuration: (Int) -> Unit,
    onSelectAudioMode: (AudioFilterMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xF0121214),
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = if (settings.safeModeEnabled) Color.White else TextMuted,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Live Safe Filter",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                }
                Switch(
                    checked = settings.safeModeEnabled,
                    onCheckedChange = { onToggleSafeMode() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ObsidianBg,
                        checkedTrackColor = Color.White,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = SurfaceElevated,
                    ),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("FILTER MODE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterMode.entries.forEach { mode ->
                        SheetGlassPill(
                            text = mode.shortLabel,
                            selected = settings.filterMode == mode,
                            onClick = { onSelectFilterMode(mode) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("SKIP DURATION", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10, 15, 30).forEach { sec ->
                        SheetGlassPill(
                            text = "${sec}s",
                            selected = settings.skipDurationSeconds == sec,
                            onClick = { onSelectSkipDuration(sec) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            DetectorMiniRow(
                label = "Block Adult Scenes",
                enabled = settings.blockAdultScenes,
                threshold = settings.adultThreshold.coerceAtLeast(ContentFilterEngine.MIN_SAFE_THRESHOLD),
                onToggle = onToggleBlockAdult,
                onThresholdChange = onAdultThresholdChange,
            )
            DetectorMiniRow(
                label = "Block Violence / Fight Scenes",
                enabled = settings.blockViolenceScenes,
                threshold = settings.violenceThreshold.coerceAtLeast(ContentFilterEngine.MIN_SAFE_THRESHOLD),
                onToggle = onToggleBlockViolence,
                onThresholdChange = onViolenceThresholdChange,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("AUDIO ACTION (AUTO SKIP)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AudioFilterMode.entries.forEach { audio ->
                        SheetGlassPill(
                            text = audio.shortLabel,
                            selected = settings.audioFilterMode == audio,
                            onClick = { onSelectAudioMode(audio) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetectorMiniRow(
    label: String,
    enabled: Boolean,
    threshold: Float,
    onToggle: (Boolean) -> Unit,
    onThresholdChange: (Float) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = RoundedCornerShape(16.dp),
                tint = Color(0xFF18181A),
                fillAlpha = 0.62f,
                accentBorder = if (enabled) Color.White.copy(alpha = 0.50f) else null,
                elevation = 6.dp,
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) TextPrimary else TextMuted,
            )
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ObsidianBg,
                    checkedTrackColor = Color.White,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = SurfaceElevated,
                ),
            )
        }
        if (enabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Confidence (1s confirm)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(
                    text = String.format(Locale.US, "> %.2f", threshold),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                )
            }
            Slider(
                value = threshold.coerceIn(ContentFilterEngine.MIN_SAFE_THRESHOLD, 0.98f),
                onValueChange = onThresholdChange,
                valueRange = ContentFilterEngine.MIN_SAFE_THRESHOLD..0.98f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = SurfaceElevated,
                ),
            )
        }
    }
}

@Composable
private fun SheetGlassPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .liquidGlass(
                shape = RoundedCornerShape(14.dp),
                tint = if (selected) Color.White else SurfaceCard,
                fillAlpha = if (selected) 0.24f else 0.62f,
                accentBorder = if (selected) Color.White else null,
                elevation = 6.dp,
            )
            .liquidBounceClick(rippleColor = Color.White, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) Color.White else TextSecondary,
            maxLines = 1,
        )
    }
}
