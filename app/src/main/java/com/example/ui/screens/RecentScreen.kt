package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.RecentVideoEntity
import com.example.ui.RecentFilterChip
import com.example.ui.components.formatDuration
import com.example.ui.components.formatFileSize
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.liquidBounceClick
import com.example.ui.theme.liquidGlass

@Composable
fun RecentScreen(
    videos: List<RecentVideoEntity>,
    searchQuery: String,
    selectedChip: RecentFilterChip,
    onSearchChange: (String) -> Unit,
    onSelectChip: (RecentFilterChip) -> Unit,
    onOpenVideo: (RecentVideoEntity) -> Unit,
    onDeleteVideo: (String) -> Unit,
    onClearAll: () -> Unit,
    onPickVideo: () -> Unit,
    onOpenDemo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = Color(0xF0141416),
            title = { Text("Clear recent history?", color = TextPrimary) },
            text = {
                Text(
                    "Removes watch history and resume positions from Halal Player. Your video files stay untouched.",
                    color = TextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAll()
                        showClearDialog = false
                    },
                    modifier = Modifier.testTag("confirm_clear_history_button"),
                ) { Text("Clear", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Recent Videos",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Stored only on your device",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                if (videos.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .liquidGlass(shape = CircleShape, tint = Color(0xFF1A1A1C), fillAlpha = 0.62f, elevation = 6.dp)
                            .liquidBounceClick { showClearDialog = true }
                            .testTag("clear_history_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Clear all recent videos",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search filename or format…", color = TextMuted) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.testTag("clear_search_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                                tint = TextSecondary,
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White.copy(alpha = 0.65f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                    focusedContainerColor = Color(0x88141416),
                    unfocusedContainerColor = Color(0x66121214),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .testTag("recent_search_input"),
            )

            Spacer(Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(RecentFilterChip.entries) { chip ->
                    val selected = chip == selectedChip
                    LiquidGlassPillButton(
                        onClick = { onSelectChip(chip) },
                        shape = RoundedCornerShape(14.dp),
                        tint = if (selected) Color.White else Color(0xFF18181A),
                        fillAlpha = if (selected) 0.22f else 0.56f,
                        accentBorder = if (selected) Color.White else null,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("chip_${chip.name.lowercase()}"),
                    ) {
                        Text(
                            text = chip.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else TextSecondary,
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (videos.isEmpty()) {
                LiquidEmptyRecentState(
                    isSearching = searchQuery.isNotBlank() || selectedChip != RecentFilterChip.ALL,
                    onPickVideo = onPickVideo,
                    onOpenDemo = onOpenDemo,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 118.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(videos, key = { it.uri }) { item ->
                        LiquidRecentRowCard(
                            item = item,
                            onPlay = { onOpenVideo(item) },
                            onDelete = { onDeleteVideo(item.uri) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidRecentRowCard(
    item: RecentVideoEntity,
    onPlay: () -> Unit,
    onDelete: () -> Unit,
) {
    val progress = if (item.durationMs > 0L) {
        (item.lastPositionMs.toFloat() / item.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = RoundedCornerShape(20.dp), tint = Color(0xFF141416), fillAlpha = 0.62f, elevation = 10.dp)
            .liquidBounceClick(onClick = onPlay)
            .testTag("recent_video_card")
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(74.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(0.8.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(14.dp)),
        ) {
            Image(
                painter = painterResource(
                    if (item.isDemo) R.drawable.img_demo_nature_1797670142564
                    else R.drawable.img_demo_city_1797670145284
                ),
                contentDescription = item.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(5.dp),
            ) {
                FormatBadge(item.formatLabel)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(30.dp)
                    .liquidGlass(shape = CircleShape, tint = Color.Black, fillAlpha = 0.56f, elevation = 0.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            LinearProgressIndicator(
                progress = { progress },
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.2f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.5.dp),
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${formatDuration(item.lastPositionMs)} / ${formatDuration(item.durationMs)} • ${formatFileSize(item.fileSizeBytes)}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
            )
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (item.scenesFiltered > 0) {
                    Row(
                        modifier = Modifier
                            .liquidGlass(
                                shape = RoundedCornerShape(8.dp),
                                tint = Color(0xFF242426),
                                fillAlpha = 0.72f,
                                accentBorder = Color.White.copy(alpha = 0.55f),
                                borderWidth = 0.6.dp,
                                elevation = 0.dp,
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("${item.scenesFiltered} filtered", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .liquidGlass(
                                shape = RoundedCornerShape(8.dp),
                                tint = Color(0xFF1C1C1E),
                                fillAlpha = 0.65f,
                                accentBorder = Color.White.copy(alpha = 0.35f),
                                borderWidth = 0.6.dp,
                                elevation = 0.dp,
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text("Clean", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
                Text(formatRelativeTime(item.lastPlayedAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_recent_item"),
        ) {
            Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = stringResource(R.string.cd_delete_item),
                tint = TextMuted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun LiquidEmptyRecentState(
    isSearching: Boolean,
    onPickVideo: () -> Unit,
    onOpenDemo: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .liquidGlass(shape = RoundedCornerShape(24.dp), tint = Color(0xFF18181A), fillAlpha = 0.64f, elevation = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.VideoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = if (isSearching) "No matching videos" else "No recent videos yet",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isSearching) {
                "Try clearing your search or choosing another format."
            } else {
                "Play any local video or launch the interactive demo reel."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
        )
        if (!isSearching) {
            Spacer(Modifier.height(22.dp))
            LiquidGlassPillButton(
                onClick = onPickVideo,
                tint = Color.White,
                fillAlpha = 0.22f,
                accentBorder = Color.White,
                modifier = Modifier.testTag("empty_pick_video_button"),
            ) {
                Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.pick_video), color = Color.White, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(10.dp))
            LiquidGlassPillButton(
                onClick = onOpenDemo,
                tint = Color(0xFF1A1A1C),
                fillAlpha = 0.62f,
                modifier = Modifier.testTag("empty_demo_button"),
            ) {
                Text(stringResource(R.string.try_demo), color = TextPrimary, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
