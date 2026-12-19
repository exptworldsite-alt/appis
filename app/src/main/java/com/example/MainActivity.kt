package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.SafeWatchViewModel
import com.example.ui.player.VideoPlayerScreen
import com.example.ui.screens.AiFilterStudioScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RecentScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LiquidGlassBackground
import com.example.ui.theme.SafeWatchTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.liquidBounceClick
import com.example.ui.theme.liquidGlass
import kotlinx.coroutines.delay

object SafeWatchRoutes {
    const val ROUTE_MAIN = "main"
    const val ROUTE_PLAYER = "player"
}

enum class SafeWatchTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    AI_FILTER(
        label = "AI Filter",
        selectedIcon = Icons.Filled.Shield,
        unselectedIcon = Icons.Outlined.Shield,
        testTag = "nav_ai_filter",
    ),
    HOME(
        label = "Videos",
        selectedIcon = Icons.Filled.VideoLibrary,
        unselectedIcon = Icons.Outlined.VideoLibrary,
        testTag = "nav_home",
    ),
    RECENT(
        label = "Recent",
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_recent",
    ),
    SETTINGS(
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings",
    ),
}

class MainActivity : ComponentActivity() {

    private val viewModel: SafeWatchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val incomingVideoUri: Uri? = if (intent?.action == Intent.ACTION_VIEW) {
            intent.data
        } else null

        setContent {
            SafeWatchTheme {
                SafeWatchApp(
                    viewModel = viewModel,
                    initialExternalUri = incomingVideoUri,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_VIEW) {
            intent.data?.let { uri ->
                viewModel.openVideoUri(uri) { }
            }
        }
    }
}

@Composable
private fun SafeWatchApp(
    viewModel: SafeWatchViewModel,
    initialExternalUri: Uri?,
) {
    val context = LocalContext.current
    val navController = rememberNavController()

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val hasStoragePermission by viewModel.hasStoragePermission.collectAsStateWithLifecycle()
    val isScanningStorage by viewModel.isScanningStorage.collectAsStateWithLifecycle()
    val filteredLocalVideos by viewModel.filteredLocalVideos.collectAsStateWithLifecycle()
    val folders by viewModel.videoFolders.collectAsStateWithLifecycle()
    val selectedFolder by viewModel.selectedFolder.collectAsStateWithLifecycle()
    val homeSearchQuery by viewModel.homeSearchQuery.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val sortAscending by viewModel.sortAscending.collectAsStateWithLifecycle()

    val recentVideos by viewModel.recentVideos.collectAsStateWithLifecycle()
    val filteredRecent by viewModel.filteredRecentVideos.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedChip by viewModel.selectedChip.collectAsStateWithLifecycle()

    val activeVideo by viewModel.activeVideo.collectAsStateWithLifecycle()
    val activeInitialPos by viewModel.activeInitialPositionMs.collectAsStateWithLifecycle()
    val activePlaylist by viewModel.activePlaylist.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(SafeWatchTab.AI_FILTER) }
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1100L)
        showSplash = false
    }

    val requiredStoragePermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_VIDEO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.onStoragePermissionUpdated(granted)
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            requiredStoragePermission,
        ) == PackageManager.PERMISSION_GRANTED
        viewModel.onStoragePermissionUpdated(granted)
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.openVideoUri(uri) {
                navController.navigate(SafeWatchRoutes.ROUTE_PLAYER) {
                    launchSingleTop = true
                }
            }
        }
    }

    fun launchVideoPicker() {
        videoPickerLauncher.launch(
            arrayOf("video/mp4", "video/x-matroska", "video/webm", "video/*")
        )
    }

    LaunchedEffect(initialExternalUri) {
        if (initialExternalUri != null) {
            viewModel.openVideoUri(initialExternalUri) {
                navController.navigate(SafeWatchRoutes.ROUTE_PLAYER) {
                    launchSingleTop = true
                }
            }
        }
    }

    LiquidGlassBackground {
        NavHost(
            navController = navController,
            startDestination = SafeWatchRoutes.ROUTE_MAIN,
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { it / 4 },
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow),
                ) + fadeIn(tween(240))
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -it / 6 },
                    animationSpec = tween(220),
                ) + fadeOut(tween(180))
            },
            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -it / 6 },
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow),
                ) + fadeIn(tween(220))
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { it / 3 },
                    animationSpec = tween(220),
                ) + fadeOut(tween(180))
            },
            modifier = Modifier.fillMaxSize(),
        ) {
            composable(SafeWatchRoutes.ROUTE_MAIN) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavigationRail = maxWidth >= 600.dp

                    val contentBody: @Composable (Modifier) -> Unit = { bodyModifier ->
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                val direction = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                                (slideInHorizontally(
                                    animationSpec = spring(
                                        dampingRatio = 0.86f,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                    initialOffsetX = { direction * (it / 5) },
                                ) + fadeIn(tween(220))) togetherWith
                                    (slideOutHorizontally(
                                        animationSpec = tween(180),
                                        targetOffsetX = { -direction * (it / 6) },
                                    ) + fadeOut(tween(160)))
                            },
                            label = "liquid_tab_slide",
                            modifier = bodyModifier,
                        ) { tab ->
                            when (tab) {
                                SafeWatchTab.AI_FILTER -> AiFilterStudioScreen()

                                SafeWatchTab.HOME -> HomeScreen(
                                    settings = settings,
                                    hasStoragePermission = hasStoragePermission,
                                    isScanningStorage = isScanningStorage,
                                    localVideos = filteredLocalVideos,
                                    folders = folders,
                                    selectedFolder = selectedFolder,
                                    searchQuery = homeSearchQuery,
                                    sortOption = sortOption,
                                    sortAscending = sortAscending,
                                    recentVideos = recentVideos,
                                    loadThumbnail = viewModel::loadThumbnail,
                                    onToggleSafeMode = viewModel::toggleSafeMode,
                                    onRequestStoragePermission = {
                                        storagePermissionLauncher.launch(requiredStoragePermission)
                                    },
                                    onRescanStorage = viewModel::scanDeviceVideos,
                                    onSelectFolder = viewModel::selectFolder,
                                    onSearchChange = viewModel::updateHomeSearchQuery,
                                    onSelectSortOption = viewModel::selectSortOption,
                                    onOpenLocalVideo = { item ->
                                        viewModel.openLocalVideo(item) {
                                            navController.navigate(SafeWatchRoutes.ROUTE_PLAYER) {
                                                launchSingleTop = true
                                            }
                                        }
                                    },
                                    onPickVideoFromFiles = ::launchVideoPicker,
                                    onOpenDemo = {
                                        viewModel.openDemoVideo {
                                            navController.navigate(SafeWatchRoutes.ROUTE_PLAYER) {
                                                launchSingleTop = true
                                            }
                                        }
                                    },
                                    onOpenRecent = { item ->
                                        viewModel.openRecentVideo(item) {
                                            navController.navigate(SafeWatchRoutes.ROUTE_PLAYER) {
                                                launchSingleTop = true
                                            }
                                        }
                                    },
                                )

                                SafeWatchTab.RECENT -> RecentScreen(
                                    videos = filteredRecent,
                                    searchQuery = searchQuery,
                                    selectedChip = selectedChip,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onSelectChip = viewModel::selectRecentChip,
                                    onOpenVideo = { item ->
                                        viewModel.openRecentVideo(item) {
                                            navController.navigate(SafeWatchRoutes.ROUTE_PLAYER) {
                                                launchSingleTop = true
                                            }
                                        }
                                    },
                                    onDeleteVideo = viewModel::deleteRecentVideo,
                                    onClearAll = viewModel::clearRecentHistory,
                                    onPickVideo = ::launchVideoPicker,
                                    onOpenDemo = {
                                        viewModel.openDemoVideo {
                                            navController.navigate(SafeWatchRoutes.ROUTE_PLAYER) {
                                                launchSingleTop = true
                                            }
                                        }
                                    },
                                )

                                SafeWatchTab.SETTINGS -> SettingsScreen(
                                    settings = settings,
                                    adultEngineLabel = viewModel.filterEngine.adultEngineLabel,
                                    violenceEngineLabel = viewModel.filterEngine.violenceEngineLabel,
                                    onToggleSafeMode = viewModel::toggleSafeMode,
                                    onToggleBlockAdult = viewModel::setBlockAdultScenes,
                                    onToggleBlockViolence = viewModel::setBlockViolenceScenes,
                                    onSelectFilterMode = viewModel::setFilterMode,
                                    onAdultThresholdChange = viewModel::setAdultThreshold,
                                    onViolenceThresholdChange = viewModel::setViolenceThreshold,
                                    onSelectSkipDuration = viewModel::setSkipDuration,
                                    onSelectAudioMode = viewModel::setAudioFilterMode,
                                    onSelectDefaultAspectRatio = viewModel::setDefaultAspectRatio,
                                )
                            }
                        }
                    }

                    if (useNavigationRail) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            NavigationRail(
                                containerColor = Color(0xCC0D0D0F),
                                contentColor = TextPrimary,
                            ) {
                                SafeWatchTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label,
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = Color.White,
                                            selectedTextColor = Color.White,
                                            indicatorColor = Color(0xFF28282A),
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted,
                                        ),
                                        modifier = Modifier.testTag(tab.testTag),
                                    )
                                }
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                contentBody(Modifier.fillMaxSize())
                            }
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            contentBody(Modifier.fillMaxSize())

                            // Floating iOS 26 Liquid Glass Bottom Dock with sliding liquid bubble
                            LiquidGlassBottomDock(
                                currentTab = currentTab,
                                onSelectTab = { currentTab = it },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                            )
                        }
                    }
                }
            }

            composable(SafeWatchRoutes.ROUTE_PLAYER) {
                val video = activeVideo
                if (video != null) {
                    val idx = activePlaylist.indexOfFirst { it.uri == video.uri }
                    val hasPrev = idx > 0
                    val hasNext = idx in 0 until (activePlaylist.size - 1)

                    VideoPlayerScreen(
                        meta = video,
                        initialPositionMs = activeInitialPos,
                        settings = settings,
                        engine = viewModel.filterEngine,
                        hasPreviousVideo = hasPrev,
                        hasNextVideo = hasNext,
                        onPreviousVideo = { viewModel.playPreviousVideo() },
                        onNextVideo = { viewModel.playNextVideo() },
                        onToggleSafeMode = viewModel::toggleSafeMode,
                        onToggleBlockAdult = viewModel::setBlockAdultScenes,
                        onToggleBlockViolence = viewModel::setBlockViolenceScenes,
                        onSelectFilterMode = viewModel::setFilterMode,
                        onAdultThresholdChange = viewModel::setAdultThreshold,
                        onViolenceThresholdChange = viewModel::setViolenceThreshold,
                        onSelectSkipDuration = viewModel::setSkipDuration,
                        onSelectAudioMode = viewModel::setAudioFilterMode,
                        onDefaultAspectRatioChange = viewModel::setDefaultAspectRatio,
                        onPersistProgress = { pos, dur, filtered ->
                            viewModel.persistPlaybackProgress(video, pos, dur, filtered)
                        },
                        onBack = { navController.popBackStack() },
                    )
                } else {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                }
            }
        }

        // Pure black Splash Screen overlay with Halal Player logo
        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.92f),
            exit = fadeOut(tween(420)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.halal_player_logo),
                        contentDescription = "Halal Player splash logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(152.dp),
                    )
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = "Halal Player",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                        ),
                        color = Color.White,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "OFFLINE CLEAN PLAYER",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                        color = TextSecondary,
                    )
                }
            }
        }
    }
}

/**
 * Floating iOS 26 Liquid Glass bottom bar with animated sliding liquid bubble indicator.
 */
@Composable
private fun LiquidGlassBottomDock(
    currentTab: SafeWatchTab,
    onSelectTab: (SafeWatchTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = SafeWatchTab.entries
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .liquidGlass(
                shape = RoundedCornerShape(34.dp),
                tint = Color(0xFF101012),
                fillAlpha = 0.72f,
                borderWidth = 1.2.dp,
                elevation = 20.dp,
            )
            .padding(6.dp),
    ) {
        val tabWidth = maxWidth / tabs.size
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * currentTab.ordinal,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
            label = "liquid_nav_bubble",
        )

        // Sliding monochrome liquid glass bubble pill
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .liquidGlass(
                    shape = RoundedCornerShape(28.dp),
                    tint = Color.White,
                    fillAlpha = 0.20f,
                    accentBorder = Color.White.copy(alpha = 0.65f),
                    borderWidth = 1.dp,
                    elevation = 8.dp,
                ),
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                val selected = currentTab == tab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .liquidBounceClick(rippleColor = Color.White) {
                            onSelectTab(tab)
                        }
                        .testTag(tab.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        tint = if (selected) Color.White else TextMuted,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) Color.White else TextMuted,
                    )
                }
            }
        }
    }
}
