package com.example.ui.windows

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.LiveSystemStatus
import com.example.data.WallpaperOption
import com.example.ui.theme.LocalMacGlass

@Composable
fun SettingsWindowContent(
    currentWallpaper: WallpaperOption,
    darkMode: Boolean,
    showWidgets: Boolean,
    dockMagnification: Boolean,
    showDesktopLabels: Boolean,
    systemStatus: LiveSystemStatus,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onSetDarkMode: (Boolean) -> Unit,
    onToggleWidgets: () -> Unit,
    onToggleDockMag: () -> Unit,
    onToggleLabels: () -> Unit,
    onOpenHomeSettings: () -> Unit,
) {
    val glass = LocalMacGlass.current
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Appearance section
        SettingsGroup(title = "Appearance") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ModeChoiceCard(
                    label = "Dark Mode",
                    selected = darkMode,
                    icon = Icons.Rounded.DarkMode,
                    onClick = { onSetDarkMode(true) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_dark_mode"),
                )
                ModeChoiceCard(
                    label = "Light Mode",
                    selected = !darkMode,
                    icon = Icons.Rounded.LightMode,
                    onClick = { onSetDarkMode(false) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_light_mode"),
                )
            }
        }

        // Wallpaper Gallery
        SettingsGroup(title = "Dynamic Wallpapers") {
            val rows = WallpaperOption.entries.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pair.forEach { option ->
                            WallpaperCard(
                                option = option,
                                selected = option == currentWallpaper,
                                onClick = { onSelectWallpaper(option) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // Desktop & Dock Toggles
        SettingsGroup(title = "Desktop & Dock") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ToggleRow(
                    title = "Show Desktop Widgets",
                    subtitle = "Display Clock, Calendar, Weather, Battery & System cards",
                    checked = showWidgets,
                    onCheckedChange = { onToggleWidgets() },
                )
                ToggleRow(
                    title = "Dock Magnification",
                    subtitle = "Smoothly enlarge Dock icons as you drag across them",
                    checked = dockMagnification,
                    onCheckedChange = { onToggleDockMag() },
                )
                ToggleRow(
                    title = "Desktop Icon Labels",
                    subtitle = "Show titles under shortcut icons on the right edge",
                    checked = showDesktopLabels,
                    onCheckedChange = { onToggleLabels() },
                )
            }
        }

        // Default Android Launcher Action
        SettingsGroup(title = "Android Integration") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "${systemStatus.deviceModel} • Android ${systemStatus.androidVersion}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = glass.textPrimary,
                    )
                    Text(
                        text = "${systemStatus.resolutionText} • ${systemStatus.refreshRateHz} Hz • ${systemStatus.cpuCores} cores",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary,
                    )
                }
                Button(
                    onClick = onOpenHomeSettings,
                    colors = ButtonDefaults.buttonColors(containerColor = glass.accent),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.size(6.dp))
                    Text("Default Home")
                    Spacer(Modifier.size(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit,
) {
    val glass = LocalMacGlass.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(glass.tileSurface)
                .border(0.7.dp, glass.windowBorder, RoundedCornerShape(14.dp))
                .padding(14.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun ModeChoiceCard(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalMacGlass.current
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(if (selected) glass.accent.copy(alpha = 0.22f) else Color.Transparent)
            .border(
                width = if (selected) 1.5.dp else 0.8.dp,
                color = if (selected) glass.accent else glass.windowBorder,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) glass.accent else glass.textSecondary,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
            color = glass.textPrimary,
        )
    }
}

@Composable
private fun WallpaperCard(
    option: WallpaperOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalMacGlass.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(option.drawableRes)
    } else null
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .border(
                width = if (selected) 2.dp else 0.7.dp,
                color = if (selected) glass.accent else glass.windowBorder,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .testTag("wallpaper_option_${option.id}"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = option.drawableRes,
                contentDescription = option.title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f),
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(22.dp),
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = option.title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textPrimary,
                maxLines = 1,
            )
            Text(
                text = option.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = glass.textSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val glass = LocalMacGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = glass.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = glass.textSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = glass.accent),
        )
    }
}
