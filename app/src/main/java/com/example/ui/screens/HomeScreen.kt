package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.RecentVideoEntity
import com.example.data.model.LocalVideoItem
import com.example.data.model.SafeWatchSettings
import com.example.data.model.VideoFolderSummary
import com.example.data.model.VideoSortOption
import com.example.ui.components.formatDuration
import com.example.ui.components.formatFileSize
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.liquidBounceClick
import com.example.ui.theme.liquidGlass
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Halal Player library styled in pure Black + White + Grey iOS 26 Liquid Glass.
 * Displays full-width wide banner video cards with Sort By [Name | Date | Size | Duration].
 */
@Composable
fun HomeScreen(
    settings: SafeWatchSettings,
    hasStoragePermission: Boolean,
    isScanningStorage: Boolean,
    localVideos: List<LocalVideoItem>,
    folders: List<VideoFolderSummary>,
    selectedFolder: String,
    searchQuery: String,
    sortOption: VideoSortOption,
    sortAscending: Boolean,
    recentVideos: List<RecentVideoEntity>,
    loadThumbnail: suspend (String) -> Bitmap?,
    onToggleSafeMode: () -> Unit,
    onRequestStoragePermission: () -> Unit,
    onRescanStorage: () -> Unit,
    onSelectFolder: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectSortOption: (VideoSortOption) -> Unit,
    onOpenLocalVideo: (LocalVideoItem) -> Unit,
    onPickVideoFromFiles: () -> Unit,
    onOpenDemo: () -> Unit,
    onOpenRecent: (RecentVideoEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Floating Monochrome Glass Top Brand Bar + Halal Player Logo + Safe Mode Pill
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 10.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .liquidGlass(
                                shape = RoundedCornerShape(14.dp),
                                tint = Color(0xFF0A0A0C),
                                fillAlpha = 0.85f,
                                accentBorder = Color.White.copy(alpha = 0.45f),
                                elevation = 12.dp,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.halal_player_logo),
                            contentDescription = "Halal Player logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Halal Player",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                        )
                        Text(
                            text = "OFFLINE CLEAN PLAYER",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LiquidGlassPillButton(
                        onClick = onToggleSafeMode,
                        tint = if (settings.safeModeEnabled) Color.White else Color(0xFF1A1A1C),
                        fillAlpha = if (settings.safeModeEnabled) 0.22f else 0.62f,
                        accentBorder = if (settings.safeModeEnabled) Color.White else null,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("home_safe_mode_pill"),
                    ) {
                        Icon(
                            imageVector = if (settings.safeModeEnabled) {
                                Icons.Filled.Shield
                            } else {
                                Icons.Outlined.Shield
                            },
                            contentDescription = null,
                            tint = if (settings.safeModeEnabled) Color.White else TextMuted,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (settings.safeModeEnabled) "Safe ON" else "Safe OFF",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (settings.safeModeEnabled) Color.White else TextSecondary,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .liquidGlass(
                                shape = CircleShape,
                                tint = Color(0xFF1A1A1C),
                                fillAlpha = 0.62f,
                                elevation = 8.dp,
                            )
                            .liquidBounceClick(onClick = onPickVideoFromFiles)
                            .testTag("pick_video_files_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FolderOpen,
                            contentDescription = "Open from File Manager or Google Drive",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // 2. Frosted Monochrome Glass Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search videos or folders…", color = TextMuted) },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = TextSecondary)
                        }
                    } else if (hasStoragePermission) {
                        IconButton(
                            onClick = onRescanStorage,
                            modifier = Modifier.testTag("rescan_storage_icon"),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Scan again", tint = TextSecondary)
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
                    .testTag("home_search_input"),
            )
        }

        // 3. Recent Videos Row
        if (recentVideos.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Recent Videos",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(recentVideos.take(10), key = { "recent_${it.uri}" }) { item ->
                            LiquidRecentCard(
                                item = item,
                                loadThumbnail = loadThumbnail,
                                onClick = { onOpenRecent(item) },
                            )
                        }
                    }
                }
            }
        }

        // 4. Frosted Monochrome Glass Interactive Test Reel Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(
                        shape = RoundedCornerShape(20.dp),
                        tint = Color(0xFF141416),
                        fillAlpha = 0.62f,
                        accentBorder = Color.White.copy(alpha = 0.45f),
                        elevation = 12.dp,
                    )
                    .liquidBounceClick(rippleColor = Color.White, onClick = onOpenDemo)
                    .testTag("try_demo_card")
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_demo_nature_1797670142564),
                        contentDescription = "Demo test reel",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.38f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "INTERACTIVE TEST REEL",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                    Text(
                        text = "Try Blackout, Blur, Skip & Gestures",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // 5. Storage Permission Gate OR Folder Row + Sort By Bar + Wide Banner Movie List
        if (!hasStoragePermission) {
            item {
                LiquidStoragePermissionCard(
                    onAllowClick = onRequestStoragePermission,
                    onPickManualClick = onPickVideoFromFiles,
                )
            }
        } else {
            if (folders.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Folders",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(folders, key = { it.name }) { folder ->
                                val selected = folder.name == selectedFolder
                                LiquidGlassPillButton(
                                    onClick = { onSelectFolder(folder.name) },
                                    shape = RoundedCornerShape(14.dp),
                                    tint = if (selected) Color.White else Color(0xFF18181A),
                                    fillAlpha = if (selected) 0.22f else 0.56f,
                                    accentBorder = if (selected) Color.White else null,
                                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 12.dp),
                                    modifier = Modifier.testTag("folder_chip_${folder.name}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Folder,
                                        contentDescription = null,
                                        tint = if (selected) Color.White else TextSecondary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "${folder.name} (${folder.count})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else TextSecondary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sort By Bar: [Name] [Date] [Size] [Duration]
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) {
                                "Search Results (${localVideos.size})"
                            } else {
                                "$selectedFolder (${localVideos.size})"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                        )
                        if (isScanningStorage) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Sort:",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(VideoSortOption.entries, key = { it.name }) { option ->
                                val selected = option == sortOption
                                LiquidGlassPillButton(
                                    onClick = { onSelectSortOption(option) },
                                    shape = RoundedCornerShape(12.dp),
                                    tint = if (selected) Color.White else Color(0xFF18181A),
                                    fillAlpha = if (selected) 0.22f else 0.56f,
                                    accentBorder = if (selected) Color.White else null,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("sort_chip_${option.name.lowercase()}"),
                                ) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) Color.White else TextSecondary,
                                        maxLines = 1,
                                    )
                                    if (selected) {
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = if (sortAscending) {
                                                Icons.Filled.ArrowUpward
                                            } else {
                                                Icons.Filled.ArrowDownward
                                            },
                                            contentDescription = if (sortAscending) "Ascending" else "Descending",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (localVideos.isEmpty() && !isScanningStorage) {
                item {
                    LiquidNoVideosCard(
                        onScanAgain = onRescanStorage,
                        onPickFromDrive = onPickVideoFromFiles,
                    )
                }
            } else {
                items(localVideos, key = { it.uri }) { video ->
                    WideBannerVideoCard(
                        video = video,
                        loadThumbnail = loadThumbnail,
                        onClick = { onOpenLocalVideo(video) },
                    )
                }
            }
        }
    }
}

/**
 * Full-width long wide banner movie card with glossy Liquid Glass border.
 */
@Composable
private fun WideBannerVideoCard(
    video: LocalVideoItem,
    loadThumbnail: suspend (String) -> Bitmap?,
    onClick: () -> Unit,
) {
    var thumbnail by remember(video.uri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(video.uri) {
        thumbnail = loadThumbnail(video.uri)
    }

    val dateLabel = remember(video.dateAddedSec) {
        if (video.dateAddedSec > 0L) {
            runCatching {
                SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(video.dateAddedSec * 1000L))
            }.getOrDefault("")
        } else ""
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = RoundedCornerShape(22.dp),
                tint = Color(0xFF121214),
                fillAlpha = 0.64f,
                borderWidth = 1.dp,
                elevation = 12.dp,
            )
            .liquidBounceClick(onClick = onClick)
            .testTag("video_banner_card"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 8.5f)
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                .background(SurfaceElevated)
                .border(
                    width = 0.8.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.42f), Color.Transparent)
                    ),
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            val bmp = thumbnail
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = video.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.VideoFile,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(48.dp),
                )
            }

            // Subtle bottom vignette for crisp badge readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.14f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.62f),
                            )
                        )
                    ),
            )

            // Center translucent glass play button icon
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .liquidGlass(
                        shape = CircleShape,
                        tint = Color.Black,
                        fillAlpha = 0.44f,
                        accentBorder = Color.White.copy(alpha = 0.65f),
                        borderWidth = 1.dp,
                        elevation = 0.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
            ) {
                FormatBadge(video.formatLabel)
            }

            if (video.durationMs > 0L) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .liquidGlass(
                            shape = RoundedCornerShape(8.dp),
                            tint = Color.Black,
                            fillAlpha = 0.68f,
                            borderWidth = 0.6.dp,
                            elevation = 0.dp,
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = formatDuration(video.durationMs),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = video.displayName,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val metaParts = buildList {
                add(video.folderName)
                add(formatFileSize(video.fileSizeBytes))
                if (dateLabel.isNotBlank()) add(dateLabel)
            }
            Text(
                text = metaParts.joinToString(" • "),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LiquidRecentCard(
    item: RecentVideoEntity,
    loadThumbnail: suspend (String) -> Bitmap?,
    onClick: () -> Unit,
) {
    var thumbnail by remember(item.uri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(item.uri, item.isDemo) {
        if (!item.isDemo) {
            thumbnail = loadThumbnail(item.uri)
        }
    }

    val progress = if (item.durationMs > 0L) {
        (item.lastPositionMs.toFloat() / item.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = Modifier
            .width(196.dp)
            .liquidGlass(
                shape = RoundedCornerShape(18.dp),
                tint = Color(0xFF141416),
                fillAlpha = 0.60f,
                elevation = 10.dp,
            )
            .liquidBounceClick(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                .background(SurfaceElevated),
        ) {
            val bmp = thumbnail
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = item.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Image(
                    painter = painterResource(
                        if (item.isDemo) {
                            R.drawable.img_demo_nature_1797670142564
                        } else {
                            R.drawable.img_demo_city_1797670145284
                        }
                    ),
                    contentDescription = item.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)))
                    ),
            )
            if (item.scenesFiltered > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .liquidGlass(
                            shape = RoundedCornerShape(8.dp),
                            tint = Color(0xFF1C1C1E),
                            fillAlpha = 0.76f,
                            accentBorder = Color.White.copy(alpha = 0.55f),
                            borderWidth = 0.6.dp,
                            elevation = 0.dp,
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "${item.scenesFiltered} filtered",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }
            }
            Text(
                text = formatDuration(item.lastPositionMs),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(7.dp),
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            color = Color.White,
            trackColor = Color.White.copy(alpha = 0.16f),
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp),
        )
        Text(
            text = item.displayName,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun LiquidStoragePermissionCard(
    onAllowClick: () -> Unit,
    onPickManualClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .liquidGlass(
                shape = RoundedCornerShape(24.dp),
                tint = Color(0xFF141416),
                fillAlpha = 0.64f,
                elevation = 14.dp,
            )
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .liquidGlass(
                    shape = RoundedCornerShape(18.dp),
                    tint = Color.White,
                    fillAlpha = 0.18f,
                    accentBorder = Color.White.copy(alpha = 0.65f),
                    elevation = 10.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.PermMedia,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Auto-Scan Your Videos",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Allow local video access so Halal Player displays WhatsApp Videos, Downloads, and Movies automatically. Everything stays 100% offline.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        LiquidGlassPillButton(
            onClick = onAllowClick,
            shape = RoundedCornerShape(16.dp),
            tint = Color.White,
            fillAlpha = 0.24f,
            accentBorder = Color.White,
            contentPadding = PaddingValues(vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("grant_storage_permission_button"),
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Allow Storage Permission",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        LiquidGlassPillButton(
            onClick = onPickManualClick,
            shape = RoundedCornerShape(16.dp),
            tint = Color(0xFF1A1A1C),
            fillAlpha = 0.60f,
            contentPadding = PaddingValues(vertical = 13.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("manual_pick_video_button"),
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Pick from File Manager / Drive", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun LiquidNoVideosCard(
    onScanAgain: () -> Unit,
    onPickFromDrive: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .liquidGlass(
                shape = RoundedCornerShape(24.dp),
                tint = Color(0xFF141416),
                fillAlpha = 0.62f,
                elevation = 12.dp,
            )
            .liquidBounceClick(onClick = onScanAgain)
            .testTag("no_videos_found_card")
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(38.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "No videos found, Tap to Scan Again",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Download a video or pick one from File Manager / Google Drive.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LiquidGlassPillButton(
                onClick = onScanAgain,
                tint = Color.White,
                fillAlpha = 0.22f,
                accentBorder = Color.White,
                modifier = Modifier.testTag("scan_again_button"),
            ) {
                Text("Scan Again", color = Color.White, style = MaterialTheme.typography.labelLarge)
            }
            LiquidGlassPillButton(
                onClick = onPickFromDrive,
                tint = Color(0xFF1A1A1C),
                fillAlpha = 0.62f,
            ) {
                Text("Browse Files", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun FormatBadge(label: String) {
    Box(
        modifier = Modifier
            .liquidGlass(
                shape = RoundedCornerShape(7.dp),
                tint = Color.Black,
                fillAlpha = 0.64f,
                borderWidth = 0.6.dp,
                elevation = 0.dp,
            )
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
        )
    }
}
