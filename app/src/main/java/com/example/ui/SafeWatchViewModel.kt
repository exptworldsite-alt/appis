package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalVideoScanner
import com.example.data.local.RecentVideoEntity
import com.example.data.local.SafeWatchDatabase
import com.example.data.model.AudioFilterMode
import com.example.data.model.DemoVideoSpec
import com.example.data.model.FilterMode
import com.example.data.model.LocalVideoItem
import com.example.data.model.SafeWatchSettings
import com.example.data.model.VideoAspectRatio
import com.example.data.model.VideoFolderSummary
import com.example.data.model.VideoSortOption
import com.example.data.repository.PickedVideoMeta
import com.example.data.repository.SettingsRepository
import com.example.data.repository.VideoHistoryRepository
import com.example.engine.ContentFilterEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class RecentFilterChip(val label: String) {
    ALL("All"),
    MP4("MP4"),
    MKV("MKV"),
    WEBM("WEBM"),
    FILTERED("Filtered"),
}

class SafeWatchViewModel(application: Application) : AndroidViewModel(application) {

    private val database = SafeWatchDatabase.getInstance(application)
    private val settingsRepository = SettingsRepository(application)
    private val historyRepository = VideoHistoryRepository(application, database.recentVideoDao())
    val localVideoScanner = LocalVideoScanner(application)
    val filterEngine = ContentFilterEngine(application)

    val settings: StateFlow<SafeWatchSettings> = settingsRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SafeWatchSettings(),
        )

    val recentVideos: StateFlow<List<RecentVideoEntity>> = historyRepository.recentVideos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    // MX Player style auto-scanned device library
    private val _hasStoragePermission = MutableStateFlow(false)
    val hasStoragePermission: StateFlow<Boolean> = _hasStoragePermission.asStateFlow()

    private val _isScanningStorage = MutableStateFlow(false)
    val isScanningStorage: StateFlow<Boolean> = _isScanningStorage.asStateFlow()

    private val _localVideos = MutableStateFlow<List<LocalVideoItem>>(emptyList())
    val localVideos: StateFlow<List<LocalVideoItem>> = _localVideos.asStateFlow()

    val videoFolders: StateFlow<List<VideoFolderSummary>> = _localVideos
        .map { localVideoScanner.buildFolders(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    private val _selectedFolder = MutableStateFlow(LocalVideoScanner.ALL_FOLDERS)
    val selectedFolder: StateFlow<String> = _selectedFolder.asStateFlow()

    private val _homeSearchQuery = MutableStateFlow("")
    val homeSearchQuery: StateFlow<String> = _homeSearchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow(VideoSortOption.DATE)
    val sortOption: StateFlow<VideoSortOption> = _sortOption.asStateFlow()

    private val _sortAscending = MutableStateFlow(false)
    val sortAscending: StateFlow<Boolean> = _sortAscending.asStateFlow()

    val filteredLocalVideos: StateFlow<List<LocalVideoItem>> = combine(
        _localVideos,
        _selectedFolder,
        _homeSearchQuery,
        _sortOption,
        _sortAscending,
    ) { videos, folder, query, sort, asc ->
        val filtered = videos.filter { video ->
            val matchesFolder = folder == LocalVideoScanner.ALL_FOLDERS ||
                video.folderName.equals(folder, ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                video.displayName.contains(query, ignoreCase = true) ||
                video.folderName.contains(query, ignoreCase = true) ||
                video.formatLabel.contains(query, ignoreCase = true)
            matchesFolder && matchesQuery
        }
        val comparator: Comparator<LocalVideoItem> = when (sort) {
            VideoSortOption.NAME -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.displayName }
            VideoSortOption.DATE -> compareBy { it.dateAddedSec }
            VideoSortOption.SIZE -> compareBy { it.fileSizeBytes }
            VideoSortOption.DURATION -> compareBy { it.durationMs }
        }
        if (asc) filtered.sortedWith(comparator) else filtered.sortedWith(comparator.reversed())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    // Recent screen search & filter
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedChip = MutableStateFlow(RecentFilterChip.ALL)
    val selectedChip: StateFlow<RecentFilterChip> = _selectedChip.asStateFlow()

    val filteredRecentVideos: StateFlow<List<RecentVideoEntity>> = combine(
        recentVideos,
        _searchQuery,
        _selectedChip,
    ) { items, query, chip ->
        items.filter { item ->
            val matchesQuery = query.isBlank() ||
                item.displayName.contains(query, ignoreCase = true) ||
                item.formatLabel.contains(query, ignoreCase = true)
            val matchesChip = when (chip) {
                RecentFilterChip.ALL -> true
                RecentFilterChip.MP4 -> item.formatLabel.equals("MP4", ignoreCase = true)
                RecentFilterChip.MKV -> item.formatLabel.equals("MKV", ignoreCase = true)
                RecentFilterChip.WEBM -> item.formatLabel.equals("WEBM", ignoreCase = true)
                RecentFilterChip.FILTERED -> item.scenesFiltered > 0
            }
            matchesQuery && matchesChip
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    private val _activeVideo = MutableStateFlow<PickedVideoMeta?>(null)
    val activeVideo: StateFlow<PickedVideoMeta?> = _activeVideo.asStateFlow()

    private val _activeInitialPositionMs = MutableStateFlow(0L)
    val activeInitialPositionMs: StateFlow<Long> = _activeInitialPositionMs.asStateFlow()

    private val _isResolvingVideo = MutableStateFlow(false)
    val isResolvingVideo: StateFlow<Boolean> = _isResolvingVideo.asStateFlow()

    private val _activePlaylist = MutableStateFlow<List<PickedVideoMeta>>(emptyList())
    val activePlaylist: StateFlow<List<PickedVideoMeta>> = _activePlaylist.asStateFlow()

    fun hasPreviousVideo(): Boolean {
        val current = _activeVideo.value ?: return false
        val list = _activePlaylist.value
        val idx = list.indexOfFirst { it.uri == current.uri }
        return idx > 0
    }

    fun hasNextVideo(): Boolean {
        val current = _activeVideo.value ?: return false
        val list = _activePlaylist.value
        val idx = list.indexOfFirst { it.uri == current.uri }
        return idx in 0 until (list.size - 1)
    }

    fun playNextVideo(): Boolean {
        val current = _activeVideo.value ?: return false
        val list = _activePlaylist.value
        val idx = list.indexOfFirst { it.uri == current.uri }
        if (idx in 0 until (list.size - 1)) {
            val next = list[idx + 1]
            switchToMeta(next)
            return true
        }
        return false
    }

    fun playPreviousVideo(): Boolean {
        val current = _activeVideo.value ?: return false
        val list = _activePlaylist.value
        val idx = list.indexOfFirst { it.uri == current.uri }
        if (idx > 0) {
            val prev = list[idx - 1]
            switchToMeta(prev)
            return true
        }
        return false
    }

    private fun switchToMeta(meta: PickedVideoMeta) {
        viewModelScope.launch {
            val existing = historyRepository.getByUri(meta.uri)
            val startPos = if (existing != null &&
                existing.durationMs > 0L &&
                existing.lastPositionMs < existing.durationMs - 3000L
            ) existing.lastPositionMs else 0L
            _activeVideo.value = meta
            _activeInitialPositionMs.value = startPos
            historyRepository.saveProgress(meta, startPos, existing?.scenesFiltered ?: 0)
        }
    }

    fun onStoragePermissionUpdated(granted: Boolean) {
        _hasStoragePermission.value = granted
        if (granted) {
            scanDeviceVideos()
        }
    }

    fun scanDeviceVideos() {
        viewModelScope.launch {
            _isScanningStorage.value = true
            val found = localVideoScanner.scanAllVideos()
            _localVideos.value = found
            if (_selectedFolder.value != LocalVideoScanner.ALL_FOLDERS &&
                found.none { it.folderName == _selectedFolder.value }
            ) {
                _selectedFolder.value = LocalVideoScanner.ALL_FOLDERS
            }
            _isScanningStorage.value = false
        }
    }

    suspend fun loadThumbnail(uri: String): Bitmap? = localVideoScanner.loadThumbnail(uri)

    fun selectFolder(folderName: String) {
        _selectedFolder.value = folderName
    }

    fun updateHomeSearchQuery(query: String) {
        _homeSearchQuery.value = query
    }

    fun selectSortOption(option: VideoSortOption) {
        if (_sortOption.value == option) {
            _sortAscending.value = !_sortAscending.value
        } else {
            _sortOption.value = option
            _sortAscending.value = (option == VideoSortOption.NAME)
        }
    }

    fun toggleSafeMode() {
        viewModelScope.launch {
            settingsRepository.setSafeModeEnabled(!settings.value.safeModeEnabled)
        }
    }

    fun setBlockAdultScenes(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setBlockAdultScenes(enabled)
        }
    }

    fun setBlockViolenceScenes(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setBlockViolenceScenes(enabled)
        }
    }

    fun setFilterMode(mode: FilterMode) {
        viewModelScope.launch {
            settingsRepository.setFilterMode(mode)
        }
    }

    fun setAdultThreshold(threshold: Float) {
        viewModelScope.launch {
            settingsRepository.setAdultThreshold(threshold)
        }
    }

    fun setViolenceThreshold(threshold: Float) {
        viewModelScope.launch {
            settingsRepository.setViolenceThreshold(threshold)
        }
    }

    fun setSkipDuration(seconds: Int) {
        viewModelScope.launch {
            settingsRepository.setSkipDurationSeconds(seconds)
        }
    }

    fun setAudioFilterMode(mode: AudioFilterMode) {
        viewModelScope.launch {
            settingsRepository.setAudioFilterMode(mode)
        }
    }

    fun setShowLiveHud(show: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowLiveHud(show)
        }
    }

    fun setDefaultAspectRatio(ratio: VideoAspectRatio) {
        viewModelScope.launch {
            settingsRepository.setDefaultAspectRatio(ratio)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectRecentChip(chip: RecentFilterChip) {
        _selectedChip.value = chip
    }

    fun openLocalVideo(item: LocalVideoItem, onReady: () -> Unit) {
        viewModelScope.launch {
            val playlist = filteredLocalVideos.value.map {
                PickedVideoMeta(
                    uri = it.uri,
                    displayName = it.displayName,
                    formatLabel = it.formatLabel,
                    durationMs = it.durationMs,
                    fileSizeBytes = it.fileSizeBytes,
                    isDemo = false,
                )
            }
            _activePlaylist.value = playlist
            val meta = playlist.firstOrNull { it.uri == item.uri } ?: PickedVideoMeta(
                uri = item.uri,
                displayName = item.displayName,
                formatLabel = item.formatLabel,
                durationMs = item.durationMs,
                fileSizeBytes = item.fileSizeBytes,
                isDemo = false,
            )
            val existing = historyRepository.getByUri(meta.uri)
            val startPos = if (existing != null &&
                existing.durationMs > 0L &&
                existing.lastPositionMs < existing.durationMs - 3000L
            ) existing.lastPositionMs else 0L

            _activeVideo.value = meta
            _activeInitialPositionMs.value = startPos
            historyRepository.saveProgress(meta, startPos, existing?.scenesFiltered ?: 0)
            onReady()
        }
    }

    fun openVideoUri(uri: Uri, onReady: () -> Unit) {
        viewModelScope.launch {
            _isResolvingVideo.value = true
            val meta = historyRepository.resolveVideoMeta(uri)
            _activePlaylist.value = listOf(meta)
            val existing = historyRepository.getByUri(meta.uri)
            val startPos = if (existing != null &&
                existing.durationMs > 0L &&
                existing.lastPositionMs < existing.durationMs - 3000L
            ) existing.lastPositionMs else 0L

            _activeVideo.value = meta
            _activeInitialPositionMs.value = startPos
            historyRepository.saveProgress(meta, startPos, existing?.scenesFiltered ?: 0)
            _isResolvingVideo.value = false
            onReady()
        }
    }

    fun openRecentVideo(item: RecentVideoEntity, onReady: () -> Unit) {
        viewModelScope.launch {
            val playlist = recentVideos.value.map {
                PickedVideoMeta(
                    uri = it.uri,
                    displayName = it.displayName,
                    formatLabel = it.formatLabel,
                    durationMs = it.durationMs,
                    fileSizeBytes = it.fileSizeBytes,
                    isDemo = it.isDemo || it.uri == DemoVideoSpec.DEMO_URI,
                )
            }
            _activePlaylist.value = playlist
            val meta = playlist.firstOrNull { it.uri == item.uri } ?: PickedVideoMeta(
                uri = item.uri,
                displayName = item.displayName,
                formatLabel = item.formatLabel,
                durationMs = item.durationMs,
                fileSizeBytes = item.fileSizeBytes,
                isDemo = item.isDemo || item.uri == DemoVideoSpec.DEMO_URI,
            )
            val resumePos = if (item.durationMs > 0L && item.lastPositionMs < item.durationMs - 3000L) {
                item.lastPositionMs
            } else 0L
            _activeVideo.value = meta
            _activeInitialPositionMs.value = resumePos
            onReady()
        }
    }

    fun openDemoVideo(onReady: () -> Unit) {
        openVideoUri(Uri.parse(DemoVideoSpec.DEMO_URI), onReady)
    }

    fun persistPlaybackProgress(
        meta: PickedVideoMeta,
        positionMs: Long,
        durationMs: Long,
        scenesFiltered: Int,
    ) {
        viewModelScope.launch {
            val updated = if (durationMs > 0L) meta.copy(durationMs = durationMs) else meta
            historyRepository.saveProgress(updated, positionMs, scenesFiltered)
        }
    }

    fun deleteRecentVideo(uri: String) {
        viewModelScope.launch {
            historyRepository.deleteByUri(uri)
        }
    }

    fun clearRecentHistory() {
        viewModelScope.launch {
            historyRepository.clearAll()
        }
    }

    override fun onCleared() {
        super.onCleared()
        filterEngine.release()
    }
}
