package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R

enum class DesktopAppId(
    val title: String,
    val subtitle: String,
    val androidPackage: String?,
    val fallbackAction: String? = null,
) {
    FINDER("Finder", "Files & Storage", null),
    CHROME("Chrome", "Web Browser", "com.android.chrome", "https://www.google.com"),
    SETTINGS("Settings", "System Settings", null, android.provider.Settings.ACTION_SETTINGS),
    GALLERY("Photos", "Library & Wallpapers", "com.google.android.apps.photos"),
    YOUTUBE("YouTube", "Video & Streams", "com.google.android.youtube", "https://m.youtube.com"),
    GMAIL("Mail", "Inbox & Messages", "com.google.android.gm"),
    CALENDAR("Calendar", "Schedule & Events", "com.google.android.calendar"),
    PLAY_STORE("Play Store", "Apps & Games", "com.android.vending"),
    MUSIC("Music", "Audio Player", "com.google.android.apps.youtube.music"),
    CAMERA("Camera", "Photo & Video", "com.android.camera"),
    NOTES("Notes", "Scratchpad", null),
    SYSTEM_MONITOR("Activity", "System Monitor", null),
    WEATHER("Weather", "Forecast", null),
    ABOUT("About Pad", "Device Info", null),
}

enum class WallpaperOption(
    val id: String,
    val title: String,
    val subtitle: String,
    @param:DrawableRes val drawableRes: Int,
    val recommendsDark: Boolean,
) {
    SEQUOIA(
        id = "sequoia",
        title = "Sequoia Twilight",
        subtitle = "Deep indigo ribbons & warm amber horizon",
        drawableRes = R.drawable.img_wallpaper_sequoia_1798156214672,
        recommendsDark = true,
    ),
    SONOMA(
        id = "sonoma",
        title = "Sonoma Coast",
        subtitle = "Sunlit rolling hills & pastel mist",
        drawableRes = R.drawable.img_wallpaper_sonoma_1798156215684,
        recommendsDark = false,
    ),
    AURORA(
        id = "aurora",
        title = "Northern Aurora",
        subtitle = "Obsidian sky with emerald & violet glow",
        drawableRes = R.drawable.img_wallpaper_aurora_1798156211972,
        recommendsDark = true,
    ),
    MONTEREY(
        id = "monterey",
        title = "Monterey Flow",
        subtitle = "Velvety cobalt, magenta & rose waves",
        drawableRes = R.drawable.img_wallpaper_monterey_1798156234654,
        recommendsDark = true,
    ),
}

enum class WindowSnapMode {
    NONE,
    LEFT_HALF,
    RIGHT_HALF,
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT,
    CENTER,
    MAXIMIZED,
}

@Immutable
data class DesktopWindowState(
    val id: String,
    val appId: DesktopAppId,
    val title: String,
    val xDp: Float,
    val yDp: Float,
    val widthDp: Float,
    val heightDp: Float,
    val zIndex: Int,
    val isMinimized: Boolean = false,
    val isMaximized: Boolean = false,
    val snapMode: WindowSnapMode = WindowSnapMode.NONE,
    val restoreX: Float = xDp,
    val restoreY: Float = yDp,
    val restoreW: Float = widthDp,
    val restoreH: Float = heightDp,
    val initialFinderSection: FinderSection? = null,
)

enum class FinderSection(val label: String) {
    RECENTS("Recents"),
    DOWNLOADS("Downloads"),
    DOCUMENTS("Documents"),
    IMAGES("Images"),
    VIDEOS("Videos"),
    STORAGE("Internal Storage"),
}

enum class FinderViewMode { GRID, LIST }

enum class FileKind { FOLDER, IMAGE, VIDEO, DOCUMENT, AUDIO, ARCHIVE }

@Immutable
data class DesktopFileItem(
    val id: String,
    val name: String,
    val section: FinderSection,
    val kind: FileKind,
    val sizeLabel: String,
    val modifiedLabel: String,
    val path: String,
    val previewRes: Int? = null,
    val details: String = "",
)

@Immutable
data class DesktopShortcut(
    val id: String,
    val label: String,
    val appId: DesktopAppId,
    val finderSection: FinderSection? = null,
    val badgeColor: Color,
)

enum class MenuDropdownType {
    NONE,
    BRAND,
    FILE,
    EDIT,
    VIEW,
    WINDOW,
    HELP,
}

@Immutable
data class LiveSystemStatus(
    val batteryPercent: Int = 84,
    val isCharging: Boolean = false,
    val batteryTempC: Float = 29.4f,
    val wifiConnected: Boolean = true,
    val wifiLabel: String = "Connected",
    val mediaVolumePercent: Int = 62,
    val maxVolume: Int = 15,
    val screenBrightnessPercent: Int = 78,
    val usedRamGb: Float = 4.2f,
    val totalRamGb: Float = 12.0f,
    val usedStorageGb: Float = 74.0f,
    val totalStorageGb: Float = 256.0f,
    val deviceModel: String = "Xiaomi Pad 7",
    val androidVersion: String = "15",
    val cpuCores: Int = 8,
    val cpuAbi: String = "arm64-v8a",
    val refreshRateHz: Int = 144,
    val resolutionText: String = "3200 × 2136",
)

@Immutable
data class SimulatedControls(
    val wifiEnabled: Boolean = true,
    val bluetoothEnabled: Boolean = true,
    val airDropMode: Boolean = true,
    val focusMode: Boolean = false,
    val brightness: Float = 0.78f,
    val volume: Float = 0.62f,
    val autoAdjustWallpaperTheme: Boolean = false,
)
