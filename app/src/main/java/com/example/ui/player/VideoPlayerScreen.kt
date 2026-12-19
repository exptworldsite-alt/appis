package com.example.ui.player

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.net.Uri
import android.os.SystemClock
import android.view.Gravity
import android.view.TextureView
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import com.example.R
import com.example.data.model.AudioFilterMode
import com.example.data.model.DemoVideoSpec
import com.example.data.model.FilterMode
import com.example.data.model.SafeWatchSettings
import com.example.data.model.SceneAlertMarker
import com.example.data.model.TriggerReason
import com.example.data.model.VideoAspectRatio
import com.example.data.repository.PickedVideoMeta
import com.example.engine.BeepAlertPlayer
import com.example.engine.ContentFilterEngine
import com.example.ui.components.formatDuration
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.liquidBounceClick
import com.example.ui.theme.liquidGlass
import kotlinx.coroutines.delay

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(
    meta: PickedVideoMeta,
    initialPositionMs: Long,
    settings: SafeWatchSettings,
    engine: ContentFilterEngine,
    hasPreviousVideo: Boolean,
    hasNextVideo: Boolean,
    onPreviousVideo: () -> Unit,
    onNextVideo: () -> Unit,
    onToggleSafeMode: () -> Unit,
    onToggleBlockAdult: (Boolean) -> Unit,
    onToggleBlockViolence: (Boolean) -> Unit,
    onSelectFilterMode: (FilterMode) -> Unit,
    onAdultThresholdChange: (Float) -> Unit,
    onViolenceThresholdChange: (Float) -> Unit,
    onSelectSkipDuration: (Int) -> Unit,
    onSelectAudioMode: (AudioFilterMode) -> Unit,
    onDefaultAspectRatioChange: (VideoAspectRatio) -> Unit,
    onPersistProgress: (positionMs: Long, durationMs: Long, scenesFiltered: Int) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    val beepPlayer = remember { BeepAlertPlayer() }

    var isFullscreen by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(!meta.isDemo) }
    var playbackError by remember { mutableStateOf<String?>(null) }

    // Video Aspect Ratio state (Default = Fit to Screen, NEVER Stretch!)
    var currentAspectRatio by remember { mutableStateOf(settings.defaultAspectRatio) }
    var aspectToastText by remember { mutableStateOf<String?>(null) }
    var sourceVideoRatio by remember { mutableFloatStateOf(16f / 9f) }

    var currentPositionMs by remember(meta.uri) { mutableLongStateOf(initialPositionMs) }
    var durationMs by remember(meta.uri) {
        mutableLongStateOf(if (meta.isDemo) DemoVideoSpec.DEMO_DURATION_MS else meta.durationMs)
    }

    // Silent background detection state (ZERO debug numbers rendered on screen!)
    var activeTriggerReason by remember(meta.uri) { mutableStateOf(TriggerReason.NONE) }
    var isSceneUnsafe by remember(meta.uri) { mutableStateOf(false) }
    var unsafeFirstDetectedMs by remember(meta.uri) { mutableLongStateOf(-1L) }
    var lastAutoSkipMs by remember(meta.uri) { mutableLongStateOf(-10_000L) }
    var scenesFilteredCount by remember(meta.uri) { mutableIntStateOf(0) }
    val timelineMarkers = remember(meta.uri) { mutableStateListOf<SceneAlertMarker>() }

    // Gestures: Brightness, Volume, Horizontal Seek Preview, Double-Tap Feedback
    var showBrightnessHud by remember { mutableStateOf(false) }
    var brightnessFraction by remember { mutableFloatStateOf(0.55f) }
    var showVolumeHud by remember { mutableStateOf(false) }
    var volumeFraction by remember {
        mutableFloatStateOf(
            runCatching {
                audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() /
                    audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            }.getOrDefault(0.5f)
        )
    }
    var isDraggingSeek by remember { mutableStateOf(false) }
    var dragSeekStartMs by remember { mutableLongStateOf(0L) }
    var dragSeekTargetMs by remember { mutableLongStateOf(0L) }
    var dragSeekDeltaMs by remember { mutableLongStateOf(0L) }
    var doubleTapFeedback by remember { mutableStateOf<Pair<Boolean, Long>?>(null) }

    var textureViewRef by remember { mutableStateOf<TextureView?>(null) }
    var aspectFrameRef by remember { mutableStateOf<AspectRatioFrameLayout?>(null) }

    val exoPlayer = remember(meta.uri) {
        if (meta.isDemo) {
            null
        } else {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(Uri.parse(meta.uri)))
                if (initialPositionMs > 0L) seekTo(initialPositionMs)
                playWhenReady = true
                prepare()
            }
        }
    }

    fun applyAspectRatioToView(
        frame: AspectRatioFrameLayout?,
        mode: VideoAspectRatio,
        videoRatio: Float,
    ) {
        if (frame == null) return
        val safeRatio = if (videoRatio.isFinite() && videoRatio > 0.1f) videoRatio else 16f / 9f
        when (mode) {
            VideoAspectRatio.FIT -> {
                frame.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                frame.setAspectRatio(safeRatio)
            }
            VideoAspectRatio.FILL -> {
                frame.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                frame.setAspectRatio(safeRatio)
            }
            VideoAspectRatio.STRETCH -> {
                frame.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL
                frame.setAspectRatio(safeRatio)
            }
            VideoAspectRatio.RATIO_16_9 -> {
                frame.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                frame.setAspectRatio(16f / 9f)
            }
            VideoAspectRatio.RATIO_4_3 -> {
                frame.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                frame.setAspectRatio(4f / 3f)
            }
        }
    }

    fun cycleAspectRatio() {
        val next = currentAspectRatio.next()
        currentAspectRatio = next
        onDefaultAspectRatioChange(next)
        applyAspectRatioToView(aspectFrameRef, next, sourceVideoRatio)
        aspectToastText = "Aspect: ${next.label}"
        controlsVisible = true
    }

    fun seekToPosition(targetMs: Long) {
        val clamped = targetMs.coerceIn(0L, durationMs.coerceAtLeast(1L))
        currentPositionMs = clamped
        exoPlayer?.seekTo(clamped)
        unsafeFirstDetectedMs = -1L
        isSceneUnsafe = false
        activeTriggerReason = TriggerReason.NONE
        exoPlayer?.volume = 1f
    }

    fun skipForwardSeconds(seconds: Int) {
        seekToPosition(currentPositionMs + (seconds * 1000L))
        doubleTapFeedback = Pair(true, System.currentTimeMillis())
    }

    fun jumpBy(deltaMs: Long) {
        seekToPosition(currentPositionMs + deltaMs)
    }

    fun togglePlayPause() {
        if (meta.isDemo) {
            isPlaying = !isPlaying
        } else {
            exoPlayer?.let { p ->
                if (p.isPlaying) p.pause() else p.play()
            }
        }
        controlsVisible = true
    }

    fun applyFullscreen(full: Boolean) {
        isFullscreen = full
        activity?.let { act ->
            act.requestedOrientation = if (full) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            val controller = WindowCompat.getInsetsController(act.window, act.window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (full) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    BackHandler {
        if (isFullscreen) {
            applyFullscreen(false)
        } else {
            onPersistProgress(currentPositionMs, durationMs, scenesFilteredCount)
            onBack()
        }
    }

    LaunchedEffect(currentAspectRatio, sourceVideoRatio, aspectFrameRef) {
        applyAspectRatioToView(aspectFrameRef, currentAspectRatio, sourceVideoRatio)
    }

    DisposableEffect(exoPlayer) {
        engine.resetTemporalState()
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    val computed = (videoSize.width.toFloat() * videoSize.pixelWidthHeightRatio) /
                        videoSize.height.toFloat()
                    if (computed.isFinite() && computed > 0.1f) {
                        sourceVideoRatio = computed
                    }
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY && exoPlayer != null) {
                    val d = exoPlayer.duration
                    if (d > 0L) durationMs = d
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                playbackError = "Unable to play this video format. Try MP4, MKV, or WEBM."
                isBuffering = false
            }
        }
        exoPlayer?.addListener(listener)

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                exoPlayer?.pause()
                onPersistProgress(currentPositionMs, durationMs, scenesFilteredCount)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            onPersistProgress(currentPositionMs, durationMs, scenesFilteredCount)
            lifecycleOwner.lifecycle.removeObserver(observer)
            exoPlayer?.removeListener(listener)
            exoPlayer?.release()
            beepPlayer.release()
            if (isFullscreen) {
                applyFullscreen(false)
            }
        }
    }

    // Smooth timeline ticker (250ms)
    LaunchedEffect(meta.uri, isPlaying) {
        while (isPlaying) {
            if (meta.isDemo) {
                delay(250L)
                val next = currentPositionMs + 250L
                currentPositionMs = if (next >= durationMs) 0L else next
            } else {
                exoPlayer?.let { p ->
                    currentPositionMs = p.currentPosition.coerceAtLeast(0L)
                    if (p.duration > 0L) durationMs = p.duration
                }
                delay(250L)
            }
        }
    }

    // BACKGROUND 500ms TFLite NSFW + VIOLENCE AI LOOP (1s confirmation delay, zero debug text!)
    LaunchedEffect(meta.uri, isPlaying, settings) {
        while (true) {
            if (isPlaying && settings.safeModeEnabled) {
                val result = if (meta.isDemo) {
                    engine.evaluateDemoScore(currentPositionMs, settings)
                } else {
                    val bmp = runCatching { textureViewRef?.getBitmap(224, 224) }.getOrNull()
                    if (bmp != null) {
                        val res = engine.analyzeFrame(bmp, settings, currentPositionMs)
                        if (!bmp.isRecycled) bmp.recycle()
                        res
                    } else null
                }

                if (result != null) {
                    if (result.isUnsafe) {
                        val now = SystemClock.elapsedRealtime()
                        if (unsafeFirstDetectedMs < 0L) {
                            unsafeFirstDetectedMs = now
                        }
                        val confirmed = (now - unsafeFirstDetectedMs) >= ContentFilterEngine.CONFIRMATION_DELAY_MS
                        if (confirmed) {
                            val enteredNewUnsafe = !isSceneUnsafe
                            isSceneUnsafe = true
                            activeTriggerReason = result.triggerReason

                            // BLACKOUT & BLUR Modes: NEVER pause, NEVER auto-skip, ALWAYS 100% muted!
                            when (settings.filterMode) {
                                FilterMode.BLACKOUT, FilterMode.BLUR -> {
                                    exoPlayer?.volume = 0f
                                }
                                FilterMode.SKIP -> {
                                    when (settings.audioFilterMode) {
                                        AudioFilterMode.MUTE -> exoPlayer?.volume = 0f
                                        AudioFilterMode.BEEP -> {
                                            exoPlayer?.volume = 0f
                                            beepPlayer.playAlertBeep(200)
                                        }
                                        AudioFilterMode.CONTINUE -> exoPlayer?.volume = 1f
                                    }
                                }
                            }

                            if (enteredNewUnsafe) {
                                scenesFilteredCount++
                                timelineMarkers.add(
                                    SceneAlertMarker(
                                        positionMs = currentPositionMs,
                                        reason = result.triggerReason,
                                        score = result.displayScore,
                                        modeUsed = settings.filterMode,
                                    )
                                )
                            }

                            // Auto-skip runs ONLY in FilterMode.SKIP
                            if (settings.filterMode == FilterMode.SKIP &&
                                currentPositionMs - lastAutoSkipMs > 2500L
                            ) {
                                lastAutoSkipMs = currentPositionMs
                                val skipMs = settings.skipDurationSeconds * 1000L
                                val target = (currentPositionMs + skipMs).coerceIn(0L, durationMs.coerceAtLeast(1L))
                                currentPositionMs = target
                                exoPlayer?.seekTo(target)
                                delay(950L)
                                unsafeFirstDetectedMs = -1L
                                isSceneUnsafe = false
                                activeTriggerReason = TriggerReason.NONE
                                exoPlayer?.volume = 1f
                            }
                        }
                    } else {
                        unsafeFirstDetectedMs = -1L
                        isSceneUnsafe = false
                        activeTriggerReason = TriggerReason.NONE
                        exoPlayer?.volume = 1f
                    }
                }
            } else if (!settings.safeModeEnabled) {
                unsafeFirstDetectedMs = -1L
                isSceneUnsafe = false
                activeTriggerReason = TriggerReason.NONE
                exoPlayer?.volume = 1f
            }
            delay(ContentFilterEngine.SCAN_INTERVAL_MS) // 500ms
        }
    }

    // Auto-hide chrome & HUD badges smoothly
    LaunchedEffect(controlsVisible, isPlaying, showFilterSheet) {
        if (controlsVisible && isPlaying && !showFilterSheet) {
            delay(4000L)
            controlsVisible = false
        }
    }
    LaunchedEffect(aspectToastText) {
        if (aspectToastText != null) {
            delay(1400L)
            aspectToastText = null
        }
    }
    LaunchedEffect(showBrightnessHud, brightnessFraction) {
        if (showBrightnessHud) {
            delay(1000L)
            showBrightnessHud = false
        }
    }
    LaunchedEffect(showVolumeHud, volumeFraction) {
        if (showVolumeHud) {
            delay(1000L)
            showVolumeHud = false
        }
    }
    LaunchedEffect(doubleTapFeedback) {
        if (doubleTapFeedback != null) {
            delay(750L)
            doubleTapFeedback = null
        }
    }

    val overlayActive = settings.safeModeEnabled && isSceneUnsafe
    val animatedBlurRadius by animateDpAsState(
        targetValue = if (overlayActive && settings.filterMode == FilterMode.BLUR) 72.dp else 0.dp,
        animationSpec = tween(durationMillis = 220),
        label = "liquid_blur_radius",
    )

    if (showFilterSheet) {
        PlayerFilterSheet(
            settings = settings,
            onToggleSafeMode = onToggleSafeMode,
            onToggleBlockAdult = onToggleBlockAdult,
            onToggleBlockViolence = onToggleBlockViolence,
            onSelectFilterMode = onSelectFilterMode,
            onAdultThresholdChange = onAdultThresholdChange,
            onViolenceThresholdChange = onViolenceThresholdChange,
            onSelectSkipDuration = onSelectSkipDuration,
            onSelectAudioMode = onSelectAudioMode,
            onDismiss = { showFilterSheet = false },
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        val totalWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val totalHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // Video Render Surface with smooth Blur transition & AspectRatioFrameLayout (default FIT)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (animatedBlurRadius > 0.dp) Modifier.blur(animatedBlurRadius) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            if (meta.isDemo) {
                DemoReelCanvas(
                    positionMs = currentPositionMs,
                    aspectRatio = currentAspectRatio,
                )
            } else if (exoPlayer != null) {
                AndroidView(
                    factory = { ctx ->
                        FrameLayout(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                            )
                            val aspectFrame = AspectRatioFrameLayout(ctx).apply {
                                layoutParams = FrameLayout.LayoutParams(
                                    FrameLayout.LayoutParams.MATCH_PARENT,
                                    FrameLayout.LayoutParams.MATCH_PARENT,
                                    Gravity.CENTER,
                                )
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            }
                            val tv = TextureView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                )
                            }
                            aspectFrame.addView(tv)
                            addView(aspectFrame)
                            exoPlayer.setVideoTextureView(tv)
                            aspectFrameRef = aspectFrame
                            textureViewRef = tv
                        }
                    },
                    update = { frameLayout ->
                        val af = frameLayout.getChildAt(0) as? AspectRatioFrameLayout
                        aspectFrameRef = af
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // MX Player Gesture Layer:
        // - Single Tap: Toggle controls
        // - Double Tap Left/Right: -10s / +10s
        // - Horizontal Swipe Left/Right: Seek with live time preview pill
        // - Vertical Swipe Left/Right: Brightness / Volume
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(meta.uri) {
                    detectTapGestures(
                        onTap = { controlsVisible = !controlsVisible },
                        onDoubleTap = { offset ->
                            val forward = offset.x >= totalWidthPx / 2f
                            jumpBy(if (forward) 10_000L else -10_000L)
                            doubleTapFeedback = Pair(forward, System.currentTimeMillis())
                        },
                    )
                }
                .pointerInput(meta.uri, durationMs) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDraggingSeek = true
                            dragSeekStartMs = currentPositionMs
                            dragSeekTargetMs = currentPositionMs
                            dragSeekDeltaMs = 0L
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val rangeMs = durationMs.coerceAtLeast(30_000L).coerceAtMost(180_000L)
                            val delta = ((dragAmount / totalWidthPx) * rangeMs).toLong()
                            dragSeekDeltaMs += delta
                            dragSeekTargetMs = (dragSeekStartMs + dragSeekDeltaMs)
                                .coerceIn(0L, durationMs.coerceAtLeast(1L))
                        },
                        onDragEnd = {
                            if (isDraggingSeek) {
                                seekToPosition(dragSeekTargetMs)
                            }
                            isDraggingSeek = false
                        },
                        onDragCancel = {
                            isDraggingSeek = false
                        },
                    )
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, dragAmount ->
                        change.consume()
                        val deltaFraction = (-dragAmount / (totalHeightPx * 0.65f))
                        if (change.position.x < totalWidthPx / 2f) {
                            val next = (brightnessFraction + deltaFraction).coerceIn(0.05f, 1.0f)
                            brightnessFraction = next
                            showBrightnessHud = true
                            activity?.window?.let { win ->
                                val lp: WindowManager.LayoutParams = win.attributes
                                lp.screenBrightness = next
                                win.attributes = lp
                            }
                        } else {
                            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                .coerceAtLeast(1)
                            val next = (volumeFraction + deltaFraction).coerceIn(0f, 1f)
                            volumeFraction = next
                            showVolumeHud = true
                            audioManager.setStreamVolume(
                                AudioManager.STREAM_MUSIC,
                                (next * maxVol).toInt(),
                                0,
                            )
                        }
                    }
                },
        )

        // BLACKOUT / BLUR Mode Overlay (100% black or heavy blur + ONLY label & [Skip 10s][Skip 15s][Skip 30s])
        UnsafeSceneOverlay(
            visible = overlayActive && settings.filterMode != FilterMode.SKIP,
            filterMode = settings.filterMode,
            onSkipSeconds = { sec -> skipForwardSeconds(sec) },
        )

        // Top Floating Liquid Glass Skip Banner (Auto-Skip Mode only)
        UnsafeSceneSkipBanner(
            visible = overlayActive && settings.filterMode == FilterMode.SKIP,
            reason = activeTriggerReason,
            onSkipSeconds = { sec -> skipForwardSeconds(sec) },
            modifier = Modifier.align(Alignment.TopCenter),
        )

        // Buffering Spinner
        if (isBuffering && playbackError == null) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        // Aspect Ratio Toast Pill
        AnimatedVisibility(
            visible = aspectToastText != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 74.dp),
        ) {
            Row(
                modifier = Modifier
                    .liquidGlass(
                        shape = RoundedCornerShape(999.dp),
                        tint = Color(0xFF141416),
                        fillAlpha = 0.78f,
                        accentBorder = Color.White.copy(alpha = 0.65f),
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = aspectToastText.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
            }
        }

        // Horizontal Swipe Seek Preview Glass Pill
        SeekPreviewGlassPill(
            visible = isDraggingSeek,
            targetPositionMs = dragSeekTargetMs,
            durationMs = durationMs,
            deltaMs = dragSeekDeltaMs,
            modifier = Modifier.align(Alignment.Center),
        )

        // Double-Tap `-10s` / `+10s` Floating Liquid Glass Badge
        doubleTapFeedback?.let { (isForward, _) ->
            DoubleTapRippleBadge(
                text = if (isForward) "+10s" else "-10s",
                isForward = isForward,
                modifier = Modifier
                    .align(if (isForward) Alignment.CenterEnd else Alignment.CenterStart)
                    .padding(horizontal = 42.dp),
            )
        }

        // Brightness / Volume Vertical Glass Meters
        if (showBrightnessHud) {
            GestureMeterOverlay(
                isBrightness = true,
                fraction = brightnessFraction,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 26.dp),
            )
        }
        if (showVolumeHud) {
            GestureMeterOverlay(
                isBrightness = false,
                fraction = volumeFraction,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 26.dp),
            )
        }

        // Playback Error Glass Card
        if (playbackError != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .liquidGlass(
                        shape = RoundedCornerShape(22.dp),
                        tint = Color(0xFF141416),
                        accentBorder = Color.White.copy(alpha = 0.6f),
                    )
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(playbackError.orEmpty(), color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Text("Try opening another video file.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }

        // FLOATING LIQUID GLASS VIDEO CONTROLS (No solid black bar!)
        AnimatedVisibility(
            visible = controlsVisible && !overlayActive,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(220)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top Floating Glass Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .liquidGlass(shape = CircleShape, fillAlpha = 0.56f, elevation = 10.dp)
                            .liquidBounceClick {
                                if (isFullscreen) {
                                    applyFullscreen(false)
                                } else {
                                    onPersistProgress(currentPositionMs, durationMs, scenesFilteredCount)
                                    onBack()
                                }
                            }
                            .testTag("player_back_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .liquidGlass(shape = RoundedCornerShape(22.dp), fillAlpha = 0.52f, elevation = 8.dp)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = meta.displayName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${meta.formatLabel} • ${settings.filterMode.shortLabel} • ${currentAspectRatio.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (settings.safeModeEnabled) Color.White else TextSecondary,
                            maxLines = 1,
                        )
                    }

                    LiquidGlassPillButton(
                        onClick = { showFilterSheet = true },
                        tint = if (settings.safeModeEnabled) Color.White else Color(0xFF1C1C1E),
                        fillAlpha = if (settings.safeModeEnabled) 0.24f else 0.62f,
                        accentBorder = if (settings.safeModeEnabled) Color.White else null,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("player_filter_sheet_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = stringResource(R.string.cd_filter_menu),
                            tint = if (settings.safeModeEnabled) Color.White else TextSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (settings.safeModeEnabled) "SAFE" else "OFF",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                        )
                    }
                }

                // Center Floating Liquid Glass Transport: Prev | -10s | Big Glowing Play/Pause | +10s | Next
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassTransportCircle(
                        sizeDp = 48,
                        enabled = hasPreviousVideo,
                        onClick = onPreviousVideo,
                        testTag = "player_prev_button",
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipPrevious,
                            contentDescription = "Previous video",
                            tint = if (hasPreviousVideo) Color.White else TextMuted,
                            modifier = Modifier.size(26.dp),
                        )
                    }

                    GlassTransportCircle(
                        sizeDp = 50,
                        onClick = {
                            jumpBy(-10_000L)
                            doubleTapFeedback = Pair(false, System.currentTimeMillis())
                        },
                        testTag = "player_rewind_button",
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay10,
                            contentDescription = stringResource(R.string.cd_rewind),
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }

                    // Big Glowing Monochrome Liquid Glass Play/Pause Button
                    Box(
                        modifier = Modifier
                            .size(78.dp)
                            .shadow(
                                elevation = 24.dp,
                                shape = CircleShape,
                                spotColor = Color.White.copy(alpha = 0.45f),
                                ambientColor = Color.White.copy(alpha = 0.25f),
                            )
                            .liquidGlass(
                                shape = CircleShape,
                                tint = Color.White,
                                fillAlpha = 0.24f,
                                accentBorder = Color.White.copy(alpha = 0.90f),
                                borderWidth = 1.5.dp,
                                elevation = 20.dp,
                            )
                            .liquidBounceClick(rippleColor = Color.White) { togglePlayPause() }
                            .testTag("player_play_pause_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_pause),
                            tint = Color.White,
                            modifier = Modifier.size(42.dp),
                        )
                    }

                    GlassTransportCircle(
                        sizeDp = 50,
                        onClick = {
                            jumpBy(10_000L)
                            doubleTapFeedback = Pair(true, System.currentTimeMillis())
                        },
                        testTag = "player_forward_button",
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Forward10,
                            contentDescription = stringResource(R.string.cd_forward),
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }

                    GlassTransportCircle(
                        sizeDp = 48,
                        enabled = hasNextVideo,
                        onClick = onNextVideo,
                        testTag = "player_next_button",
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "Next video",
                            tint = if (hasNextVideo) Color.White else TextMuted,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }

                // Bottom Floating Liquid Glass Pill Dock (NO solid black bar!)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .liquidGlass(
                            shape = RoundedCornerShape(26.dp),
                            tint = Color(0xFF101012),
                            fillAlpha = 0.64f,
                            elevation = 16.dp,
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    // Thin glass progress bar with glowing white dot + scene markers
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Slider(
                            value = if (durationMs > 0L) {
                                (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                            } else 0f,
                            onValueChange = { frac ->
                                seekToPosition((frac * durationMs).toLong())
                            },
                            thumb = {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .shadow(
                                            elevation = 12.dp,
                                            shape = CircleShape,
                                            spotColor = Color.White,
                                            ambientColor = Color.White,
                                        )
                                        .clip(CircleShape)
                                        .background(Color.White),
                                )
                            },
                            track = { sliderState ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color.White.copy(alpha = 0.22f)),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(sliderState.value.coerceIn(0f, 1f))
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(Color(0xFFA1A1A6), Color.White)
                                                )
                                            ),
                                    )
                                }
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = Color.White,
                                inactiveTrackColor = Color.White.copy(alpha = 0.2f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_seek_slider"),
                        )

                        // Timeline unsafe-scene markers
                        if (durationMs > 0L && timelineMarkers.isNotEmpty()) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp)
                                    .height(6.dp),
                            ) {
                                val trackPx = constraints.maxWidth.toFloat()
                                timelineMarkers.forEach { marker ->
                                    val fraction = (marker.positionMs.toFloat() / durationMs.toFloat())
                                        .coerceIn(0f, 1f)
                                    val markerColor = if (marker.reason == TriggerReason.VIOLENCE) {
                                        Color(0xFFAEAEB2)
                                    } else Color.White
                                    Box(
                                        modifier = Modifier
                                            .offset { IntOffset((trackPx * fraction).toInt(), 0) }
                                            .width(4.dp)
                                            .fillMaxHeight()
                                            .clip(CircleShape)
                                            .background(markerColor),
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${formatDuration(currentPositionMs)} / ${formatDuration(durationMs)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .liquidGlass(shape = CircleShape, fillAlpha = 0.45f, elevation = 4.dp)
                                    .liquidBounceClick { showFilterSheet = true }
                                    .testTag("player_tune_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = stringResource(R.string.cd_filter_menu),
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            // Aspect Ratio button right next to Fullscreen button
                            LiquidGlassPillButton(
                                onClick = { cycleAspectRatio() },
                                tint = Color(0xFF1C1C1E),
                                fillAlpha = 0.60f,
                                accentBorder = Color.White.copy(alpha = 0.55f),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                modifier = Modifier.testTag("player_aspect_ratio_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AspectRatio,
                                    contentDescription = "Cycle aspect ratio",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = currentAspectRatio.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .liquidGlass(shape = CircleShape, fillAlpha = 0.45f, elevation = 4.dp)
                                    .liquidBounceClick { applyFullscreen(!isFullscreen) }
                                    .testTag("player_fullscreen_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isFullscreen) {
                                        Icons.Filled.FullscreenExit
                                    } else {
                                        Icons.Filled.Fullscreen
                                    },
                                    contentDescription = stringResource(R.string.cd_fullscreen),
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassTransportCircle(
    sizeDp: Int,
    onClick: () -> Unit,
    testTag: String,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .liquidGlass(
                shape = CircleShape,
                tint = Color(0xFF18181A),
                fillAlpha = if (enabled) 0.62f else 0.30f,
                elevation = 10.dp,
            )
            .liquidBounceClick(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/**
 * Built-in 60s Dual-Filter Test Reel respecting selected VideoAspectRatio.
 */
@Composable
private fun DemoReelCanvas(
    positionMs: Long,
    aspectRatio: VideoAspectRatio,
) {
    val second = (positionMs / 1000L) % 60L
    val isAdultTrigger = second in 12..22
    val isViolenceTrigger = second in 36..46

    val contentScale = when (aspectRatio) {
        VideoAspectRatio.FIT, VideoAspectRatio.RATIO_16_9, VideoAspectRatio.RATIO_4_3 -> ContentScale.Fit
        VideoAspectRatio.FILL -> ContentScale.Crop
        VideoAspectRatio.STRETCH -> ContentScale.FillBounds
    }

    val containerModifier = when (aspectRatio) {
        VideoAspectRatio.RATIO_16_9 -> Modifier.fillMaxWidth().aspectRatio(16f / 9f)
        VideoAspectRatio.RATIO_4_3 -> Modifier.fillMaxWidth().aspectRatio(4f / 3f)
        else -> Modifier.fillMaxSize()
    }

    Box(
        modifier = containerModifier.background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        when {
            isAdultTrigger -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF3A3A3C), Color(0xFF161618), Color.Black)
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Adult Test Window",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                }
            }
            isViolenceTrigger -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF48484A), Color(0xFF1C1C1E), Color.Black)
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Violence Test Window",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                }
            }
            else -> {
                val useCity = second in 23..35 || second >= 47
                Image(
                    painter = painterResource(
                        id = if (useCity) {
                            R.drawable.img_demo_city_1797670145284
                        } else {
                            R.drawable.img_demo_nature_1797670142564
                        }
                    ),
                    contentDescription = "Demo reel safe scene",
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
