package com.example.ui

import android.app.Application
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DEFAULT_WELCOME_NOTE
import com.example.data.DesktopAppId
import com.example.data.DesktopPreferences
import com.example.data.DesktopWindowState
import com.example.data.FinderSection
import com.example.data.FinderViewMode
import com.example.data.LiveSystemStatus
import com.example.data.MenuDropdownType
import com.example.data.SimulatedControls
import com.example.data.SystemMonitor
import com.example.data.WallpaperOption
import com.example.data.WindowSnapMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.max
import kotlin.math.min

@Immutable
data class DesktopUiState(
    val wallpaper: WallpaperOption = WallpaperOption.SEQUOIA,
    val darkMode: Boolean = true,
    val showWidgets: Boolean = true,
    val dockMagnification: Boolean = true,
    val showDesktopLabels: Boolean = true,
    val notesContent: String = DEFAULT_WELCOME_NOTE,
    val windows: List<DesktopWindowState> = emptyList(),
    val activeWindowId: String? = null,
    val activeMenuDropdown: MenuDropdownType = MenuDropdownType.NONE,
    val controlCenterOpen: Boolean = false,
    val dockContextMenuApp: DesktopAppId? = null,
    val selectedDesktopShortcutId: String? = null,
    val finderSection: FinderSection = FinderSection.RECENTS,
    val finderViewMode: FinderViewMode = FinderViewMode.GRID,
    val finderSearchQuery: String = "",
    val finderSelectedFileId: String? = null,
    val systemStatus: LiveSystemStatus = LiveSystemStatus(),
    val simulatedControls: SimulatedControls = SimulatedControls(),
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val userPickedPhotoUris: List<Uri> = emptyList(),
    val statusToast: String? = null,
    val musicTrackIndex: Int = 0,
    val musicPlaying: Boolean = false,
    val workspaceWidthDp: Float = 1066f,
    val workspaceHeightDp: Float = 660f,
    val zCounter: Int = 10,
)

class DesktopViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = DesktopPreferences(application.applicationContext)
    val systemMonitor = SystemMonitor(application.applicationContext)

    private val _uiState = MutableStateFlow(
        DesktopUiState(
            systemStatus = systemMonitor.snapshot(),
        )
    )
    val uiState: StateFlow<DesktopUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.prefsFlow.collect { stored ->
                val wp = WallpaperOption.entries.find { it.id == stored.wallpaperId }
                    ?: WallpaperOption.SEQUOIA
                _uiState.update { state ->
                    state.copy(
                        wallpaper = wp,
                        darkMode = stored.darkMode,
                        showWidgets = stored.showWidgets,
                        dockMagnification = stored.dockMagnification,
                        showDesktopLabels = stored.showDesktopLabels,
                        notesContent = stored.notesContent,
                    )
                }
            }
        }

        // Periodic live readout refresh for clock, battery, Wi-Fi, RAM, and volume
        viewModelScope.launch {
            while (isActive) {
                val snap = systemMonitor.snapshot()
                _uiState.update { state ->
                    state.copy(
                        currentTimeMillis = System.currentTimeMillis(),
                        systemStatus = snap,
                        simulatedControls = state.simulatedControls.copy(
                            volume = snap.mediaVolumePercent / 100f,
                        ),
                    )
                }
                delay(4000L)
            }
        }
    }

    fun updateWorkspaceBounds(widthDp: Float, heightDp: Float) {
        if (widthDp <= 0f || heightDp <= 0f) return
        _uiState.update { state ->
            val clamped = state.windows.map { win ->
                if (win.isMaximized || win.snapMode != WindowSnapMode.NONE) {
                    applySnapGeometry(win, win.snapMode, widthDp, heightDp)
                } else {
                    val w = win.widthDp.coerceIn(min(300f, widthDp - 16f), widthDp)
                    val h = win.heightDp.coerceIn(min(220f, heightDp - 16f), heightDp)
                    val x = win.xDp.coerceIn(0f, max(0f, widthDp - w))
                    val y = win.yDp.coerceIn(0f, max(0f, heightDp - h))
                    win.copy(xDp = x, yDp = y, widthDp = w, heightDp = h)
                }
            }
            state.copy(
                workspaceWidthDp = widthDp,
                workspaceHeightDp = heightDp,
                windows = clamped,
            )
        }
    }

    fun dismissPopovers() {
        _uiState.update {
            it.copy(
                activeMenuDropdown = MenuDropdownType.NONE,
                controlCenterOpen = false,
                dockContextMenuApp = null,
                selectedDesktopShortcutId = null,
            )
        }
    }

    fun toggleMenuDropdown(menu: MenuDropdownType) {
        _uiState.update {
            val next = if (it.activeMenuDropdown == menu) MenuDropdownType.NONE else menu
            it.copy(
                activeMenuDropdown = next,
                controlCenterOpen = false,
                dockContextMenuApp = null,
            )
        }
    }

    fun toggleControlCenter() {
        val snap = systemMonitor.snapshot()
        _uiState.update {
            it.copy(
                controlCenterOpen = !it.controlCenterOpen,
                activeMenuDropdown = MenuDropdownType.NONE,
                dockContextMenuApp = null,
                systemStatus = snap,
            )
        }
    }

    fun showDockContextMenu(appId: DesktopAppId?) {
        _uiState.update {
            it.copy(
                dockContextMenuApp = appId,
                activeMenuDropdown = MenuDropdownType.NONE,
                controlCenterOpen = false,
            )
        }
    }

    fun selectDesktopShortcut(shortcutId: String?) {
        _uiState.update {
            it.copy(
                selectedDesktopShortcutId = shortcutId,
                activeMenuDropdown = MenuDropdownType.NONE,
                controlCenterOpen = false,
                dockContextMenuApp = null,
            )
        }
    }

    fun openOrFocusApp(
        appId: DesktopAppId,
        preferNativeIfAvailable: Boolean = false,
        initialFinderSection: FinderSection? = null,
    ) {
        dismissPopovers()

        if (preferNativeIfAvailable && appId.androidPackage != null) {
            if (systemMonitor.launchNativeApp(appId)) {
                showToast("Opening ${appId.title}...")
                return
            }
        }

        _uiState.update { state ->
            val existing = state.windows.firstOrNull { it.appId == appId }
            val nextZ = state.zCounter + 1

            if (existing != null) {
                val updated = state.windows.map { w ->
                    if (w.id == existing.id) {
                        w.copy(
                            isMinimized = false,
                            zIndex = nextZ,
                            initialFinderSection = initialFinderSection ?: w.initialFinderSection,
                        )
                    } else {
                        w
                    }
                }
                state.copy(
                    windows = updated,
                    activeWindowId = existing.id,
                    zCounter = nextZ,
                    finderSection = initialFinderSection ?: state.finderSection,
                )
            } else {
                val wsW = state.workspaceWidthDp
                val wsH = state.workspaceHeightDp
                val isPortrait = wsH > wsW
                val (prefW, prefH) = preferredWindowSize(appId, wsW, wsH, isPortrait)
                val cascadeOffset = (state.windows.size % 5) * 26f
                val baseX = ((wsW - prefW) * 0.5f + cascadeOffset - 30f).coerceIn(8f, max(8f, wsW - prefW - 8f))
                val baseY = ((wsH - prefH) * 0.4f + cascadeOffset - 24f).coerceIn(8f, max(8f, wsH - prefH - 8f))
                val newId = UUID.randomUUID().toString()
                val newWin = DesktopWindowState(
                    id = newId,
                    appId = appId,
                    title = appId.title,
                    xDp = baseX,
                    yDp = baseY,
                    widthDp = prefW,
                    heightDp = prefH,
                    zIndex = nextZ,
                    initialFinderSection = initialFinderSection,
                )
                state.copy(
                    windows = state.windows + newWin,
                    activeWindowId = newId,
                    zCounter = nextZ,
                    finderSection = initialFinderSection ?: state.finderSection,
                )
            }
        }
    }

    fun launchNativeAppDirectly(appId: DesktopAppId) {
        dismissPopovers()
        val launched = systemMonitor.launchNativeApp(appId)
        if (!launched) {
            showToast("${appId.title} isn't installed — opened inside PadOS window")
            openOrFocusApp(appId, preferNativeIfAvailable = false)
        } else {
            showToast("Launched ${appId.title}")
        }
    }

    fun focusWindow(windowId: String) {
        _uiState.update { state ->
            if (state.activeWindowId == windowId &&
                state.windows.firstOrNull { it.id == windowId }?.isMinimized == false
            ) {
                return@update state.copy(
                    activeMenuDropdown = MenuDropdownType.NONE,
                    controlCenterOpen = false,
                )
            }
            val nextZ = state.zCounter + 1
            state.copy(
                windows = state.windows.map {
                    if (it.id == windowId) it.copy(zIndex = nextZ, isMinimized = false) else it
                },
                activeWindowId = windowId,
                zCounter = nextZ,
                activeMenuDropdown = MenuDropdownType.NONE,
                controlCenterOpen = false,
            )
        }
    }

    fun closeWindow(windowId: String) {
        _uiState.update { state ->
            val remaining = state.windows.filterNot { it.id == windowId }
            val nextActive = remaining.filterNot { it.isMinimized }.maxByOrNull { it.zIndex }?.id
            state.copy(windows = remaining, activeWindowId = nextActive)
        }
    }

    fun closeAllWindows() {
        _uiState.update { it.copy(windows = emptyList(), activeWindowId = null, activeMenuDropdown = MenuDropdownType.NONE) }
    }

    fun minimizeWindow(windowId: String) {
        _uiState.update { state ->
            val updated = state.windows.map {
                if (it.id == windowId) it.copy(isMinimized = true) else it
            }
            val nextActive = updated.filterNot { it.isMinimized }.maxByOrNull { it.zIndex }?.id
            state.copy(windows = updated, activeWindowId = nextActive)
        }
    }

    fun minimizeAllWindows() {
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map { it.copy(isMinimized = true) },
                activeWindowId = null,
                activeMenuDropdown = MenuDropdownType.NONE,
            )
        }
    }

    fun toggleMaximizeWindow(windowId: String) {
        _uiState.update { state ->
            val nextZ = state.zCounter + 1
            val updated = state.windows.map { win ->
                if (win.id != windowId) return@map win
                if (win.isMaximized || win.snapMode == WindowSnapMode.MAXIMIZED) {
                    win.copy(
                        xDp = win.restoreX,
                        yDp = win.restoreY,
                        widthDp = win.restoreW,
                        heightDp = win.restoreH,
                        isMaximized = false,
                        snapMode = WindowSnapMode.NONE,
                        zIndex = nextZ,
                    )
                } else {
                    val saved = win.copy(
                        restoreX = win.xDp,
                        restoreY = win.yDp,
                        restoreW = win.widthDp,
                        restoreH = win.heightDp,
                    )
                    applySnapGeometry(
                        saved,
                        WindowSnapMode.MAXIMIZED,
                        state.workspaceWidthDp,
                        state.workspaceHeightDp,
                    ).copy(isMaximized = true, zIndex = nextZ)
                }
            }
            state.copy(windows = updated, activeWindowId = windowId, zCounter = nextZ)
        }
    }

    fun snapActiveWindow(mode: WindowSnapMode) {
        val targetId = _uiState.value.activeWindowId ?: return
        snapWindow(targetId, mode)
    }

    fun snapWindow(windowId: String, mode: WindowSnapMode) {
        _uiState.update { state ->
            val nextZ = state.zCounter + 1
            val updated = state.windows.map { win ->
                if (win.id != windowId) return@map win
                val withRestore = if (win.snapMode == WindowSnapMode.NONE && !win.isMaximized) {
                    win.copy(
                        restoreX = win.xDp,
                        restoreY = win.yDp,
                        restoreW = win.widthDp,
                        restoreH = win.heightDp,
                    )
                } else {
                    win
                }
                applySnapGeometry(
                    withRestore,
                    mode,
                    state.workspaceWidthDp,
                    state.workspaceHeightDp,
                ).copy(
                    isMaximized = mode == WindowSnapMode.MAXIMIZED,
                    isMinimized = false,
                    zIndex = nextZ,
                )
            }
            state.copy(
                windows = updated,
                activeWindowId = windowId,
                zCounter = nextZ,
                activeMenuDropdown = MenuDropdownType.NONE,
            )
        }
    }

    fun tileVisibleWindowsSideBySide() {
        _uiState.update { state ->
            val visible = state.windows.filterNot { it.isMinimized }
            if (visible.isEmpty()) return@update state.copy(activeMenuDropdown = MenuDropdownType.NONE)
            val wsW = state.workspaceWidthDp
            val wsH = state.workspaceHeightDp
            val updated = state.windows.map { win ->
                val idx = visible.indexOfFirst { it.id == win.id }
                if (idx == -1) {
                    win
                } else if (visible.size == 1) {
                    applySnapGeometry(win, WindowSnapMode.CENTER, wsW, wsH).copy(isMaximized = false)
                } else {
                    val mode = if (idx % 2 == 0) WindowSnapMode.LEFT_HALF else WindowSnapMode.RIGHT_HALF
                    applySnapGeometry(win, mode, wsW, wsH).copy(isMaximized = false)
                }
            }
            state.copy(windows = updated, activeMenuDropdown = MenuDropdownType.NONE)
        }
    }

    fun moveWindow(windowId: String, deltaXDp: Float, deltaYDp: Float) {
        _uiState.update { state ->
            val wsW = state.workspaceWidthDp
            val wsH = state.workspaceHeightDp
            state.copy(
                windows = state.windows.map { win ->
                    if (win.id != windowId) return@map win
                    if (win.isMaximized) return@map win
                    val newX = (win.xDp + deltaXDp).coerceIn(-win.widthDp * 0.4f, wsW - 80f)
                    val newY = (win.yDp + deltaYDp).coerceIn(0f, max(0f, wsH - 48f))
                    win.copy(
                        xDp = newX,
                        yDp = newY,
                        snapMode = WindowSnapMode.NONE,
                    )
                }
            )
        }
    }

    fun commitWindowDragSnap(windowId: String) {
        _uiState.update { state ->
            val win = state.windows.firstOrNull { it.id == windowId } ?: return@update state
            if (win.isMaximized) return@update state
            val wsW = state.workspaceWidthDp
            val wsH = state.workspaceHeightDp
            val edgeSnap = when {
                win.xDp < -32f -> WindowSnapMode.LEFT_HALF
                win.xDp + win.widthDp > wsW + 32f -> WindowSnapMode.RIGHT_HALF
                win.yDp <= 2f && win.widthDp < wsW * 0.9f -> WindowSnapMode.MAXIMIZED
                else -> WindowSnapMode.NONE
            }
            if (edgeSnap == WindowSnapMode.NONE) return@update state
            val snapped = applySnapGeometry(win, edgeSnap, wsW, wsH).copy(
                isMaximized = edgeSnap == WindowSnapMode.MAXIMIZED,
            )
            state.copy(
                windows = state.windows.map { if (it.id == windowId) snapped else it },
                statusToast = if (edgeSnap == WindowSnapMode.MAXIMIZED) "Window maximized" else "Snapped to edge",
            )
        }
    }

    fun resizeWindow(windowId: String, deltaWidthDp: Float, deltaHeightDp: Float) {
        _uiState.update { state ->
            val wsW = state.workspaceWidthDp
            val wsH = state.workspaceHeightDp
            state.copy(
                windows = state.windows.map { win ->
                    if (win.id != windowId) return@map win
                    val minW = min(300f, wsW - 24f)
                    val minH = min(220f, wsH - 24f)
                    val newW = (win.widthDp + deltaWidthDp).coerceIn(minW, max(minW, wsW - win.xDp))
                    val newH = (win.heightDp + deltaHeightDp).coerceIn(minH, max(minH, wsH - win.yDp))
                    win.copy(
                        widthDp = newW,
                        heightDp = newH,
                        isMaximized = false,
                        snapMode = WindowSnapMode.NONE,
                    )
                }
            )
        }
    }

    // Finder controls
    fun setFinderSection(section: FinderSection) {
        _uiState.update { it.copy(finderSection = section, finderSelectedFileId = null) }
    }

    fun setFinderViewMode(mode: FinderViewMode) {
        _uiState.update { it.copy(finderViewMode = mode) }
    }

    fun setFinderSearchQuery(query: String) {
        _uiState.update { it.copy(finderSearchQuery = query) }
    }

    fun selectFinderFile(fileId: String?) {
        _uiState.update { it.copy(finderSelectedFileId = fileId) }
    }

    // Appearance & Desktop Preferences
    fun setWallpaper(option: WallpaperOption) {
        viewModelScope.launch { prefs.setWallpaper(option.id) }
        _uiState.update {
            it.copy(
                wallpaper = option,
                darkMode = if (it.simulatedControls.autoAdjustWallpaperTheme) option.recommendsDark else it.darkMode,
            )
        }
        showToast("Wallpaper set to ${option.title}")
    }

    fun cycleWallpaper() {
        val entries = WallpaperOption.entries
        val next = entries[(entries.indexOf(_uiState.value.wallpaper) + 1) % entries.size]
        setWallpaper(next)
    }

    fun toggleDarkMode() {
        val target = !_uiState.value.darkMode
        viewModelScope.launch { prefs.setDarkMode(target) }
        _uiState.update { it.copy(darkMode = target) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefs.setDarkMode(enabled) }
        _uiState.update { it.copy(darkMode = enabled) }
    }

    fun toggleShowWidgets() {
        val target = !_uiState.value.showWidgets
        viewModelScope.launch { prefs.setShowWidgets(target) }
        _uiState.update { it.copy(showWidgets = target, activeMenuDropdown = MenuDropdownType.NONE) }
    }

    fun toggleDockMagnification() {
        val target = !_uiState.value.dockMagnification
        viewModelScope.launch { prefs.setDockMagnification(target) }
        _uiState.update { it.copy(dockMagnification = target) }
    }

    fun toggleDesktopLabels() {
        val target = !_uiState.value.showDesktopLabels
        viewModelScope.launch { prefs.setShowDesktopLabels(target) }
        _uiState.update { it.copy(showDesktopLabels = target) }
    }

    fun updateNotesContent(content: String) {
        _uiState.update { it.copy(notesContent = content) }
        viewModelScope.launch { prefs.saveNotes(content) }
    }

    // Control Center (Honest Simulation + Real Media Volume where permitted)
    fun toggleSimulatedWifi() {
        _uiState.update {
            val next = !it.simulatedControls.wifiEnabled
            it.copy(
                simulatedControls = it.simulatedControls.copy(wifiEnabled = next),
                statusToast = "Wi-Fi UI simulated ${if (next) "ON" else "OFF"} (Android restricts direct toggle)",
            )
        }
    }

    fun toggleSimulatedBluetooth() {
        _uiState.update {
            val next = !it.simulatedControls.bluetoothEnabled
            it.copy(
                simulatedControls = it.simulatedControls.copy(bluetoothEnabled = next),
                statusToast = "Bluetooth UI simulated ${if (next) "ON" else "OFF"}",
            )
        }
    }

    fun toggleSimulatedAirDrop() {
        _uiState.update {
            val next = !it.simulatedControls.airDropMode
            it.copy(simulatedControls = it.simulatedControls.copy(airDropMode = next))
        }
    }

    fun toggleSimulatedFocus() {
        _uiState.update {
            val next = !it.simulatedControls.focusMode
            it.copy(simulatedControls = it.simulatedControls.copy(focusMode = next))
        }
    }

    fun setWindowBrightness(value: Float) {
        _uiState.update {
            it.copy(simulatedControls = it.simulatedControls.copy(brightness = value.coerceIn(0.1f, 1f)))
        }
    }

    fun setVolumeSlider(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        val adjustedReal = systemMonitor.tryAdjustMediaVolume(clamped)
        _uiState.update {
            it.copy(
                simulatedControls = it.simulatedControls.copy(volume = clamped),
                systemStatus = if (adjustedReal) {
                    it.systemStatus.copy(mediaVolumePercent = (clamped * 100).toInt())
                } else {
                    it.systemStatus
                },
            )
        }
    }

    fun openSystemWifiSettings() {
        dismissPopovers()
        if (!systemMonitor.openAndroidSettings(Settings.ACTION_WIFI_SETTINGS)) {
            showToast("Unable to open Android Wi-Fi settings")
        }
    }

    fun openSystemBluetoothSettings() {
        dismissPopovers()
        if (!systemMonitor.openAndroidSettings(Settings.ACTION_BLUETOOTH_SETTINGS)) {
            showToast("Unable to open Android Bluetooth settings")
        }
    }

    fun openSystemHomeSettings() {
        dismissPopovers()
        if (!systemMonitor.openDefaultLauncherPicker()) {
            systemMonitor.openAndroidSettings(Settings.ACTION_SETTINGS)
        }
    }

    // Photos / Media
    fun addUserPickedPhotos(uris: List<Uri>) {
        if (uris.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                userPickedPhotoUris = (uris + state.userPickedPhotoUris).distinct(),
                statusToast = "Added ${uris.size} photo(s) from device",
            )
        }
    }

    // Music player
    fun toggleMusicPlayback() {
        _uiState.update { it.copy(musicPlaying = !it.musicPlaying) }
    }

    fun nextMusicTrack() {
        _uiState.update { it.copy(musicTrackIndex = (it.musicTrackIndex + 1) % 4) }
    }

    fun prevMusicTrack() {
        _uiState.update { it.copy(musicTrackIndex = (it.musicTrackIndex + 3) % 4) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(statusToast = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(statusToast = null) }
    }

    private fun preferredWindowSize(
        appId: DesktopAppId,
        wsW: Float,
        wsH: Float,
        isPortrait: Boolean,
    ): Pair<Float, Float> {
        val ratio = when (appId) {
            DesktopAppId.FINDER -> if (isPortrait) 0.94f to 0.72f else 0.72f to 0.78f
            DesktopAppId.SETTINGS -> if (isPortrait) 0.92f to 0.76f else 0.66f to 0.78f
            DesktopAppId.GALLERY -> if (isPortrait) 0.92f to 0.70f else 0.70f to 0.78f
            DesktopAppId.CALENDAR -> if (isPortrait) 0.90f to 0.64f else 0.60f to 0.72f
            DesktopAppId.NOTES -> if (isPortrait) 0.88f to 0.56f else 0.48f to 0.66f
            DesktopAppId.SYSTEM_MONITOR -> if (isPortrait) 0.90f to 0.66f else 0.58f to 0.70f
            DesktopAppId.ABOUT -> if (isPortrait) 0.82f to 0.54f else 0.38f to 0.64f
            DesktopAppId.WEATHER -> if (isPortrait) 0.86f to 0.56f else 0.46f to 0.66f
            DesktopAppId.MUSIC -> if (isPortrait) 0.84f to 0.52f else 0.40f to 0.60f
            else -> if (isPortrait) 0.88f to 0.60f else 0.56f to 0.68f
        }
        val w = (wsW * ratio.first).coerceIn(min(300f, wsW - 16f), wsW - 12f)
        val h = (wsH * ratio.second).coerceIn(min(220f, wsH - 16f), wsH - 12f)
        return w to h
    }

    private fun applySnapGeometry(
        win: DesktopWindowState,
        mode: WindowSnapMode,
        wsW: Float,
        wsH: Float,
    ): DesktopWindowState {
        val gap = 8f
        return when (mode) {
            WindowSnapMode.MAXIMIZED -> win.copy(
                xDp = gap,
                yDp = gap,
                widthDp = max(300f, wsW - gap * 2),
                heightDp = max(220f, wsH - gap * 2),
                snapMode = mode,
            )
            WindowSnapMode.LEFT_HALF -> win.copy(
                xDp = gap,
                yDp = gap,
                widthDp = max(260f, (wsW - gap * 3) / 2f),
                heightDp = max(220f, wsH - gap * 2),
                snapMode = mode,
            )
            WindowSnapMode.RIGHT_HALF -> win.copy(
                xDp = gap * 2 + (wsW - gap * 3) / 2f,
                yDp = gap,
                widthDp = max(260f, (wsW - gap * 3) / 2f),
                heightDp = max(220f, wsH - gap * 2),
                snapMode = mode,
            )
            WindowSnapMode.TOP_LEFT -> win.copy(
                xDp = gap,
                yDp = gap,
                widthDp = max(240f, (wsW - gap * 3) / 2f),
                heightDp = max(180f, (wsH - gap * 3) / 2f),
                snapMode = mode,
            )
            WindowSnapMode.TOP_RIGHT -> win.copy(
                xDp = gap * 2 + (wsW - gap * 3) / 2f,
                yDp = gap,
                widthDp = max(240f, (wsW - gap * 3) / 2f),
                heightDp = max(180f, (wsH - gap * 3) / 2f),
                snapMode = mode,
            )
            WindowSnapMode.BOTTOM_LEFT -> win.copy(
                xDp = gap,
                yDp = gap * 2 + (wsH - gap * 3) / 2f,
                widthDp = max(240f, (wsW - gap * 3) / 2f),
                heightDp = max(180f, (wsH - gap * 3) / 2f),
                snapMode = mode,
            )
            WindowSnapMode.BOTTOM_RIGHT -> win.copy(
                xDp = gap * 2 + (wsW - gap * 3) / 2f,
                yDp = gap * 2 + (wsH - gap * 3) / 2f,
                widthDp = max(240f, (wsW - gap * 3) / 2f),
                heightDp = max(180f, (wsH - gap * 3) / 2f),
                snapMode = mode,
            )
            WindowSnapMode.CENTER -> {
                val cw = min(wsW * 0.72f, wsW - gap * 2)
                val ch = min(wsH * 0.78f, wsH - gap * 2)
                win.copy(
                    xDp = (wsW - cw) / 2f,
                    yDp = (wsH - ch) / 2f,
                    widthDp = cw,
                    heightDp = ch,
                    snapMode = mode,
                )
            }
            WindowSnapMode.NONE -> win
        }
    }
}
