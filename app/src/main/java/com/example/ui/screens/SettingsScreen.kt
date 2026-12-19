package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AudioFilterMode
import com.example.data.model.FilterMode
import com.example.data.model.SafeWatchSettings
import com.example.data.model.VideoAspectRatio
import com.example.engine.BeepAlertPlayer
import com.example.engine.ContentFilterEngine
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.liquidBounceClick
import com.example.ui.theme.liquidGlass
import java.util.Locale

@Composable
fun SettingsScreen(
    settings: SafeWatchSettings,
    adultEngineLabel: String,
    violenceEngineLabel: String,
    onToggleSafeMode: () -> Unit,
    onToggleBlockAdult: (Boolean) -> Unit,
    onToggleBlockViolence: (Boolean) -> Unit,
    onSelectFilterMode: (FilterMode) -> Unit,
    onAdultThresholdChange: (Float) -> Unit,
    onViolenceThresholdChange: (Float) -> Unit,
    onSelectSkipDuration: (Int) -> Unit,
    onSelectAudioMode: (AudioFilterMode) -> Unit,
    onSelectDefaultAspectRatio: (VideoAspectRatio) -> Unit,
    modifier: Modifier = Modifier,
) {
    val beepTester = remember { BeepAlertPlayer() }
    DisposableEffect(Unit) {
        onDispose { beepTester.release() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Protection Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = "High-confidence AI filter (≥ 0.85 + 1s confirm) • 100% offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            // Master Safe Mode Monochrome Liquid Glass Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(
                            shape = RoundedCornerShape(22.dp),
                            tint = if (settings.safeModeEnabled) Color.White else Color(0xFF141416),
                            fillAlpha = if (settings.safeModeEnabled) 0.16f else 0.62f,
                            accentBorder = if (settings.safeModeEnabled) Color.White else null,
                            elevation = 14.dp,
                        )
                        .liquidBounceClick(rippleColor = Color.White, onClick = onToggleSafeMode)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = if (settings.safeModeEnabled) Color.White else TextSecondary,
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (settings.safeModeEnabled) "Safe Mode ON" else "Safe Mode OFF",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                        )
                        Text(
                            text = "Master switch for automatic scene protection",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    Switch(
                        checked = settings.safeModeEnabled,
                        onCheckedChange = { onToggleSafeMode() },
                        modifier = Modifier.testTag("settings_safe_mode_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBg,
                            checkedTrackColor = Color.White,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = SurfaceElevated,
                        ),
                    )
                }
            }

            // Filter Mode Cards (Default = Blackout Mode)
            item {
                SectionHeader(
                    title = "FILTER MODE",
                    subtitle = "Blackout & Blur keep playing silently with no auto-skip until the scene ends",
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidFilterModeCard(
                        mode = FilterMode.BLACKOUT,
                        selected = settings.filterMode == FilterMode.BLACKOUT,
                        icon = Icons.Filled.VisibilityOff,
                        onClick = { onSelectFilterMode(FilterMode.BLACKOUT) },
                    )
                    LiquidFilterModeCard(
                        mode = FilterMode.BLUR,
                        selected = settings.filterMode == FilterMode.BLUR,
                        icon = Icons.Filled.BlurOn,
                        onClick = { onSelectFilterMode(FilterMode.BLUR) },
                    )
                    LiquidFilterModeCard(
                        mode = FilterMode.SKIP,
                        selected = settings.filterMode == FilterMode.SKIP,
                        icon = Icons.Filled.FastForward,
                        onClick = { onSelectFilterMode(FilterMode.SKIP) },
                    )
                }
            }

            // Separate Adult & Violence Detectors + 0.85..0.98 Strict Sliders
            item {
                SectionHeader(
                    title = "CONTENT DETECTORS",
                    subtitle = "Minimum threshold is 0.85 with 1s confirmation to prevent false skips",
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LiquidDetectorCard(
                        title = "Block Adult Scenes",
                        subtitle = adultEngineLabel,
                        enabled = settings.blockAdultScenes,
                        threshold = settings.adultThreshold.coerceAtLeast(ContentFilterEngine.MIN_SAFE_THRESHOLD),
                        toggleTag = "toggle_block_adult",
                        sliderTag = "adult_sensitivity_slider",
                        onToggle = onToggleBlockAdult,
                        onThresholdChange = onAdultThresholdChange,
                    )
                    LiquidDetectorCard(
                        title = "Block Violence / Fight Scenes",
                        subtitle = violenceEngineLabel,
                        enabled = settings.blockViolenceScenes,
                        threshold = settings.violenceThreshold.coerceAtLeast(ContentFilterEngine.MIN_SAFE_THRESHOLD),
                        toggleTag = "toggle_block_violence",
                        sliderTag = "violence_sensitivity_slider",
                        onToggle = onToggleBlockViolence,
                        onThresholdChange = onViolenceThresholdChange,
                    )
                }
            }

            // Auto-Skip Duration: 10s / 15s / 30s
            item {
                SectionHeader(
                    title = "SKIP DURATION",
                    subtitle = "Distance used by Auto Skip Mode and the quick-skip buttons",
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    listOf(10, 15, 30).forEach { seconds ->
                        val selected = settings.skipDurationSeconds == seconds
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .liquidGlass(
                                    shape = RoundedCornerShape(18.dp),
                                    tint = if (selected) Color.White else Color(0xFF141416),
                                    fillAlpha = if (selected) 0.22f else 0.60f,
                                    accentBorder = if (selected) Color.White else null,
                                    elevation = 10.dp,
                                )
                                .liquidBounceClick(rippleColor = Color.White) {
                                    onSelectSkipDuration(seconds)
                                }
                                .testTag("skip_duration_${seconds}s")
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "${seconds}s",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) Color.White else TextPrimary,
                            )
                            Text(
                                text = if (seconds == 10) "Default" else "Skip",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color.White else TextMuted,
                            )
                        }
                    }
                }
            }

            // Default Aspect Ratio
            item {
                SectionHeader(
                    title = "DEFAULT ASPECT RATIO",
                    subtitle = "Default is Fit to Screen so videos never stretch",
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VideoAspectRatio.entries) { ratio ->
                        val selected = settings.defaultAspectRatio == ratio
                        LiquidGlassPillButton(
                            onClick = { onSelectDefaultAspectRatio(ratio) },
                            shape = RoundedCornerShape(14.dp),
                            tint = if (selected) Color.White else Color(0xFF18181A),
                            fillAlpha = if (selected) 0.22f else 0.58f,
                            accentBorder = if (selected) Color.White else null,
                            modifier = Modifier.testTag("aspect_ratio_${ratio.name.lowercase()}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AspectRatio,
                                contentDescription = null,
                                tint = if (selected) Color.White else TextSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = ratio.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else TextSecondary,
                            )
                        }
                    }
                }
            }

            // Audio Filter Card
            item {
                SectionHeader(
                    title = "AUDIO FILTER",
                    subtitle = "Action in Auto Skip Mode (Blackout & Blur modes always fully mute)",
                )
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(
                            shape = RoundedCornerShape(22.dp),
                            tint = Color(0xFF141416),
                            fillAlpha = 0.62f,
                            elevation = 12.dp,
                        ),
                ) {
                    AudioFilterMode.entries.forEachIndexed { index, mode ->
                        val selected = settings.audioFilterMode == mode
                        val icon = when (mode) {
                            AudioFilterMode.MUTE -> Icons.AutoMirrored.Filled.VolumeOff
                            AudioFilterMode.BEEP -> Icons.Filled.NotificationsActive
                            AudioFilterMode.CONTINUE -> Icons.AutoMirrored.Filled.VolumeUp
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidBounceClick { onSelectAudioMode(mode) }
                                .testTag("audio_mode_${mode.name.lowercase()}")
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .liquidGlass(
                                        shape = RoundedCornerShape(12.dp),
                                        tint = if (selected) Color.White else SurfaceElevated,
                                        fillAlpha = if (selected) 0.22f else 0.50f,
                                        accentBorder = if (selected) Color.White else null,
                                        elevation = 0.dp,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) Color.White else TextSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) Color.White else TextPrimary,
                                )
                                Text(
                                    text = mode.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                            if (mode == AudioFilterMode.BEEP) {
                                LiquidGlassPillButton(
                                    onClick = { beepTester.playAlertBeep(220) },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    accentBorder = Color.White.copy(alpha = 0.55f),
                                    modifier = Modifier.testTag("test_beep_button"),
                                ) {
                                    Text("Test", color = Color.White, style = MaterialTheme.typography.labelLarge)
                                }
                            } else if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        if (index < AudioFilterMode.entries.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .height(1.dp)
                                    .background(Color.White.copy(alpha = 0.08f)),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidDetectorCard(
    title: String,
    subtitle: String,
    enabled: Boolean,
    threshold: Float,
    toggleTag: String,
    sliderTag: String,
    onToggle: (Boolean) -> Unit,
    onThresholdChange: (Float) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = RoundedCornerShape(22.dp),
                tint = Color(0xFF141416),
                fillAlpha = 0.62f,
                accentBorder = if (enabled) Color.White.copy(alpha = 0.50f) else null,
                elevation = 10.dp,
            )
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = if (enabled) TextPrimary else TextMuted)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag(toggleTag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ObsidianBg,
                    checkedTrackColor = Color.White,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = SurfaceElevated,
                ),
            )
        }
        if (enabled) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Confidence Threshold", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(
                    text = String.format(Locale.US, "Trigger ≥ %.2f", threshold),
                    style = MaterialTheme.typography.labelMedium,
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
                    inactiveTrackColor = Color.White.copy(alpha = 0.18f),
                ),
                modifier = Modifier.testTag(sliderTag),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("0.85 (Default)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text("0.92", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text("0.98 (Max Strict)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = TextMuted,
        )
        Spacer(Modifier.height(2.dp))
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
private fun LiquidFilterModeCard(
    mode: FilterMode,
    selected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = RoundedCornerShape(20.dp),
                tint = if (selected) Color.White else Color(0xFF141416),
                fillAlpha = if (selected) 0.16f else 0.58f,
                accentBorder = if (selected) Color.White else null,
                elevation = 10.dp,
            )
            .liquidBounceClick(rippleColor = Color.White, onClick = onClick)
            .testTag("filter_mode_${mode.name.lowercase()}")
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .liquidGlass(
                    shape = RoundedCornerShape(14.dp),
                    tint = if (selected) Color.White else SurfaceElevated,
                    fillAlpha = if (selected) 0.22f else 0.50f,
                    accentBorder = if (selected) Color.White else null,
                    elevation = 0.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else TextSecondary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = mode.label,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) Color.White else TextPrimary,
            )
            Text(text = mode.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        if (selected) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Active mode",
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
