package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.DesktopAppId
import com.example.data.MenuDropdownType
import com.example.data.SampleCatalog
import com.example.ui.components.ControlCenterPopover
import com.example.ui.components.DesktopIconsGrid
import com.example.ui.components.DesktopWidgetsCluster
import com.example.ui.components.MacDock
import com.example.ui.components.MacWindowFrame
import com.example.ui.components.TopMenuBar
import com.example.ui.theme.LocalMacGlass
import com.example.ui.windows.AboutWindowContent
import com.example.ui.windows.CalendarWindowContent
import com.example.ui.windows.CompanionAppWindowContent
import com.example.ui.windows.FinderWindowContent
import com.example.ui.windows.GalleryWindowContent
import com.example.ui.windows.MusicWindowContent
import com.example.ui.windows.NotesWindowContent
import com.example.ui.windows.SettingsWindowContent
import com.example.ui.windows.SystemMonitorWindowContent
import com.example.ui.windows.WeatherWindowContent
import kotlinx.coroutines.delay

@Composable
fun DesktopScreen(
    uiState: DesktopUiState,
    viewModel: DesktopViewModel,
) {
    val glass = LocalMacGlass.current

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8),
    ) { uris ->
        viewModel.addUserPickedPhotos(uris)
    }

    // Auto-dismiss transient toast pills
    LaunchedEffect(uiState.statusToast) {
        if (uiState.statusToast != null) {
            delay(2600L)
            viewModel.clearToast()
        }
    }

    // Graceful Back navigation: close popovers first, otherwise minimize active window
    val hasOverlay = uiState.activeMenuDropdown != MenuDropdownType.NONE ||
        uiState.controlCenterOpen ||
        uiState.dockContextMenuApp != null
    val hasActiveWindow = uiState.activeWindowId != null

    BackHandler(enabled = hasOverlay || hasActiveWindow) {
        if (hasOverlay) {
            viewModel.dismissPopovers()
        } else {
            uiState.activeWindowId?.let { viewModel.minimizeWindow(it) }
        }
    }

    val activeWindowTitle = remember(uiState.activeWindowId, uiState.windows) {
        uiState.windows.firstOrNull { it.id == uiState.activeWindowId }?.title ?: "Finder"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Dynamic macOS-inspired wallpaper with smooth crossfade
        Crossfade(
            targetState = uiState.wallpaper,
            animationSpec = tween(durationMillis = 520),
            label = "wallpaper_crossfade",
        ) { option ->
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(option.drawableRes)
            } else null
            AsyncImage(
                model = option.drawableRes,
                contentDescription = option.title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Subtle scrim for crisp widget/icon readability & Control Center brightness feedback
        val dimAlpha = ((1f - uiState.simulatedControls.brightness) * 0.65f).coerceIn(0f, 0.58f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = dimAlpha + (if (uiState.darkMode) 0.08f else 0f)))
        )

        // Tap anywhere on empty wallpaper to dismiss open popovers/menus
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { viewModel.dismissPopovers() },
                )
        )

        // Main Desktop Column: Menu Bar -> Workspace -> Dock
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Menu Bar
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isCompact = maxWidth < 680.dp
                TopMenuBar(
                    activeAppTitle = activeWindowTitle,
                    activeMenu = uiState.activeMenuDropdown,
                    controlCenterOpen = uiState.controlCenterOpen,
                    darkMode = uiState.darkMode,
                    showWidgets = uiState.showWidgets,
                    dockMagnification = uiState.dockMagnification,
                    systemStatus = uiState.systemStatus,
                    simulatedControls = uiState.simulatedControls,
                    currentTimeMillis = uiState.currentTimeMillis,
                    isCompactWidth = isCompact,
                    onMenuClick = { viewModel.toggleMenuDropdown(it) },
                    onControlCenterClick = { viewModel.toggleControlCenter() },
                    onOpenApp = { app, section -> viewModel.openOrFocusApp(app, false, section) },
                    onCycleWallpaper = { viewModel.cycleWallpaper() },
                    onToggleDarkMode = { viewModel.toggleDarkMode() },
                    onToggleWidgets = { viewModel.toggleShowWidgets() },
                    onToggleDockMag = { viewModel.toggleDockMagnification() },
                    onSnapWindow = { mode -> viewModel.snapActiveWindow(mode) },
                    onTileSideBySide = { viewModel.tileVisibleWindowsSideBySide() },
                    onMinimizeAll = { viewModel.minimizeAllWindows() },
                    onCloseAll = { viewModel.closeAllWindows() },
                    onOpenHomeSettings = { viewModel.openSystemHomeSettings() },
                )
            }

            // Desktop Canvas / Window Workspace (positioned between menu bar & dock)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                val wsW = maxWidth.value
                val wsH = maxHeight.value
                val isPortrait = wsH > wsW

                LaunchedEffect(wsW, wsH) {
                    viewModel.updateWorkspaceBounds(wsW, wsH)
                }

                // Desktop layer: Widgets + Right-side Shortcut Icons
                if (isPortrait) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (uiState.showWidgets) {
                            DesktopWidgetsCluster(
                                currentTimeMillis = uiState.currentTimeMillis,
                                systemStatus = uiState.systemStatus,
                                isPortrait = true,
                                onOpenApp = { viewModel.openOrFocusApp(it) },
                            )
                        }
                        DesktopIconsGrid(
                            shortcuts = SampleCatalog.desktopShortcuts,
                            selectedShortcutId = uiState.selectedDesktopShortcutId,
                            showLabels = uiState.showDesktopLabels,
                            isPortrait = true,
                            onSelect = { viewModel.selectDesktopShortcut(it.id) },
                            onOpen = {
                                viewModel.openOrFocusApp(
                                    appId = it.appId,
                                    preferNativeIfAvailable = false,
                                    initialFinderSection = it.finderSection,
                                )
                            },
                        )
                    }
                } else {
                    // Landscape (Xiaomi Pad 7 3:2 primary layout)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 24.dp, end = 22.dp, top = 20.dp, bottom = 104.dp),
                    ) {
                        if (uiState.showWidgets) {
                            DesktopWidgetsCluster(
                                currentTimeMillis = uiState.currentTimeMillis,
                                systemStatus = uiState.systemStatus,
                                isPortrait = false,
                                onOpenApp = { viewModel.openOrFocusApp(it) },
                                modifier = Modifier.align(Alignment.TopStart),
                            )
                        }

                        DesktopIconsGrid(
                            shortcuts = SampleCatalog.desktopShortcuts,
                            selectedShortcutId = uiState.selectedDesktopShortcutId,
                            showLabels = uiState.showDesktopLabels,
                            isPortrait = false,
                            onSelect = { viewModel.selectDesktopShortcut(it.id) },
                            onOpen = {
                                viewModel.openOrFocusApp(
                                    appId = it.appId,
                                    preferNativeIfAvailable = false,
                                    initialFinderSection = it.finderSection,
                                )
                            },
                            modifier = Modifier.align(Alignment.TopEnd),
                        )
                    }
                }

                // Active Application Windows Layer
                uiState.windows.sortedBy { it.zIndex }.forEach { win ->
                    androidx.compose.animation.AnimatedVisibility(
                        visible = !win.isMinimized,
                        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.92f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
                        exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.88f),
                    ) {
                        MacWindowFrame(
                            window = win,
                            isActive = win.id == uiState.activeWindowId,
                            onFocus = { viewModel.focusWindow(win.id) },
                            onClose = { viewModel.closeWindow(win.id) },
                            onMinimize = { viewModel.minimizeWindow(win.id) },
                            onToggleMaximize = { viewModel.toggleMaximizeWindow(win.id) },
                            onSnap = { mode -> viewModel.snapWindow(win.id, mode) },
                            onDragMove = { dx, dy -> viewModel.moveWindow(win.id, dx, dy) },
                            onDragEnd = { viewModel.commitWindowDragSnap(win.id) },
                            onResize = { dw, dh -> viewModel.resizeWindow(win.id, dw, dh) },
                        ) {
                            when (win.appId) {
                                DesktopAppId.FINDER -> FinderWindowContent(
                                    activeSection = uiState.finderSection,
                                    viewMode = uiState.finderViewMode,
                                    searchQuery = uiState.finderSearchQuery,
                                    selectedFileId = uiState.finderSelectedFileId,
                                    onSectionChange = { viewModel.setFinderSection(it) },
                                    onViewModeChange = { viewModel.setFinderViewMode(it) },
                                    onSearchQueryChange = { viewModel.setFinderSearchQuery(it) },
                                    onSelectFile = { viewModel.selectFinderFile(it) },
                                    onLaunchPhotoPicker = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                        viewModel.openOrFocusApp(DesktopAppId.GALLERY)
                                    },
                                )
                                DesktopAppId.SETTINGS -> SettingsWindowContent(
                                    currentWallpaper = uiState.wallpaper,
                                    darkMode = uiState.darkMode,
                                    showWidgets = uiState.showWidgets,
                                    dockMagnification = uiState.dockMagnification,
                                    showDesktopLabels = uiState.showDesktopLabels,
                                    systemStatus = uiState.systemStatus,
                                    onSelectWallpaper = { viewModel.setWallpaper(it) },
                                    onSetDarkMode = { viewModel.setDarkMode(it) },
                                    onToggleWidgets = { viewModel.toggleShowWidgets() },
                                    onToggleDockMag = { viewModel.toggleDockMagnification() },
                                    onToggleLabels = { viewModel.toggleDesktopLabels() },
                                    onOpenHomeSettings = { viewModel.openSystemHomeSettings() },
                                )
                                DesktopAppId.GALLERY -> GalleryWindowContent(
                                    userPickedPhotoUris = uiState.userPickedPhotoUris,
                                    onPickPhotos = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onSetWallpaper = { viewModel.setWallpaper(it) },
                                )
                                DesktopAppId.CALENDAR -> CalendarWindowContent(
                                    currentTimeMillis = uiState.currentTimeMillis,
                                )
                                DesktopAppId.NOTES -> NotesWindowContent(
                                    text = uiState.notesContent,
                                    onTextChange = { viewModel.updateNotesContent(it) },
                                )
                                DesktopAppId.SYSTEM_MONITOR -> SystemMonitorWindowContent(
                                    systemStatus = uiState.systemStatus,
                                )
                                DesktopAppId.WEATHER -> WeatherWindowContent()
                                DesktopAppId.MUSIC -> MusicWindowContent(
                                    trackIndex = uiState.musicTrackIndex,
                                    isPlaying = uiState.musicPlaying,
                                    onTogglePlay = { viewModel.toggleMusicPlayback() },
                                    onNext = { viewModel.nextMusicTrack() },
                                    onPrev = { viewModel.prevMusicTrack() },
                                )
                                DesktopAppId.ABOUT -> AboutWindowContent(
                                    systemStatus = uiState.systemStatus,
                                )
                                else -> CompanionAppWindowContent(
                                    appId = win.appId,
                                    isInstalled = viewModel.systemMonitor.isAndroidAppInstalled(win.appId),
                                    onLaunchNative = { viewModel.launchNativeAppDirectly(win.appId) },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Control Center Floating Popover (Top-Right below Menu Bar)
        ControlCenterPopover(
            visible = uiState.controlCenterOpen,
            darkMode = uiState.darkMode,
            systemStatus = uiState.systemStatus,
            simulatedControls = uiState.simulatedControls,
            onToggleWifi = { viewModel.toggleSimulatedWifi() },
            onToggleBluetooth = { viewModel.toggleSimulatedBluetooth() },
            onToggleAirDrop = { viewModel.toggleSimulatedAirDrop() },
            onToggleFocus = { viewModel.toggleSimulatedFocus() },
            onToggleDarkMode = { viewModel.toggleDarkMode() },
            onBrightnessChange = { viewModel.setWindowBrightness(it) },
            onVolumeChange = { viewModel.setVolumeSlider(it) },
            onOpenWifiSettings = { viewModel.openSystemWifiSettings() },
            onOpenBluetoothSettings = { viewModel.openSystemBluetoothSettings() },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 44.dp, end = 12.dp),
        )

        // Floating macOS Glass Dock (Bottom-Center)
        BoxWithConstraints(
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            val isCompactDock = maxWidth < 680.dp
            MacDock(
                dockApps = SampleCatalog.dockApps,
                openWindows = uiState.windows,
                magnificationEnabled = uiState.dockMagnification,
                contextMenuApp = uiState.dockContextMenuApp,
                isCompactWidth = isCompactDock,
                onAppTap = { appId ->
                    // Built-in desktop windows open smoothly inside PadOS;
                    // external apps open companion window or can be launched natively via long press
                    viewModel.openOrFocusApp(appId, preferNativeIfAvailable = false)
                },
                onAppLongPress = { appId -> viewModel.showDockContextMenu(appId) },
                onLaunchNative = { appId -> viewModel.launchNativeAppDirectly(appId) },
                onOpenInWindow = { appId -> viewModel.openOrFocusApp(appId, preferNativeIfAvailable = false) },
                onMinimizeApp = { appId ->
                    uiState.windows.firstOrNull { it.appId == appId }?.let { viewModel.minimizeWindow(it.id) }
                },
                onCloseApp = { appId ->
                    uiState.windows.firstOrNull { it.appId == appId }?.let { viewModel.closeWindow(it.id) }
                },
                onDismissContextMenu = { viewModel.showDockContextMenu(null) },
            )
        }

        // Transient Toast Pill near top center
        AnimatedVisibility(
            visible = uiState.statusToast != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 50.dp),
        ) {
            uiState.statusToast?.let { msg ->
                val shape = RoundedCornerShape(50)
                Box(
                    modifier = Modifier
                        .shadow(12.dp, shape)
                        .clip(shape)
                        .background(glass.popoverSurface)
                        .border(0.8.dp, glass.popoverBorder, shape)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.textPrimary,
                    )
                }
            }
        }
    }
}
