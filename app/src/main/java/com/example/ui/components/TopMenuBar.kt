package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DesktopAppId
import com.example.data.FinderSection
import com.example.data.LiveSystemStatus
import com.example.data.MenuDropdownType
import com.example.data.SimulatedControls
import com.example.data.WindowSnapMode
import com.example.ui.theme.LocalMacGlass
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TopMenuBar(
    activeAppTitle: String,
    activeMenu: MenuDropdownType,
    controlCenterOpen: Boolean,
    darkMode: Boolean,
    showWidgets: Boolean,
    dockMagnification: Boolean,
    systemStatus: LiveSystemStatus,
    simulatedControls: SimulatedControls,
    currentTimeMillis: Long,
    isCompactWidth: Boolean,
    onMenuClick: (MenuDropdownType) -> Unit,
    onControlCenterClick: () -> Unit,
    onOpenApp: (DesktopAppId, FinderSection?) -> Unit,
    onCycleWallpaper: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleWidgets: () -> Unit,
    onToggleDockMag: () -> Unit,
    onSnapWindow: (WindowSnapMode) -> Unit,
    onTileSideBySide: () -> Unit,
    onMinimizeAll: () -> Unit,
    onCloseAll: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalMacGlass.current
    val dateFormatter = remember { SimpleDateFormat("EEE, MMM d  HH:mm", Locale.getDefault()) }
    val compactTimeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateLabel = remember(currentTimeMillis / 10000L, isCompactWidth) {
        if (isCompactWidth) {
            compactTimeFormatter.format(Date(currentTimeMillis))
        } else {
            dateFormatter.format(Date(currentTimeMillis))
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        // Glass Menu Bar Surface
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(glass.menuBarSurface)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // LEFT: Brand mark + Active app + Menus
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    // Geometric PadOS Emblem (macOS-inspired menu trigger)
                    MenuBarChip(
                        selected = activeMenu == MenuDropdownType.BRAND,
                        onClick = { onMenuClick(MenuDropdownType.BRAND) },
                        modifier = Modifier.testTag("menu_brand_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = stringResource(R.string.menu_brand_description),
                            tint = glass.menuBarText,
                            modifier = Modifier.size(16.dp),
                        )
                    }

                    Text(
                        text = activeAppTitle,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        ),
                        color = glass.menuBarText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp),
                    )

                    if (!isCompactWidth) {
                        MenuBarTextButton(
                            label = stringResource(R.string.menu_file),
                            selected = activeMenu == MenuDropdownType.FILE,
                            onClick = { onMenuClick(MenuDropdownType.FILE) },
                            tag = "menu_file_button",
                        )
                        MenuBarTextButton(
                            label = stringResource(R.string.menu_edit),
                            selected = activeMenu == MenuDropdownType.EDIT,
                            onClick = { onMenuClick(MenuDropdownType.EDIT) },
                            tag = "menu_edit_button",
                        )
                        MenuBarTextButton(
                            label = stringResource(R.string.menu_view),
                            selected = activeMenu == MenuDropdownType.VIEW,
                            onClick = { onMenuClick(MenuDropdownType.VIEW) },
                            tag = "menu_view_button",
                        )
                        MenuBarTextButton(
                            label = stringResource(R.string.menu_window),
                            selected = activeMenu == MenuDropdownType.WINDOW,
                            onClick = { onMenuClick(MenuDropdownType.WINDOW) },
                            tag = "menu_window_button",
                        )
                        MenuBarTextButton(
                            label = stringResource(R.string.menu_help),
                            selected = activeMenu == MenuDropdownType.HELP,
                            onClick = { onMenuClick(MenuDropdownType.HELP) },
                            tag = "menu_help_button",
                        )
                    } else {
                        MenuBarTextButton(
                            label = stringResource(R.string.menu_window),
                            selected = activeMenu == MenuDropdownType.WINDOW,
                            onClick = { onMenuClick(MenuDropdownType.WINDOW) },
                            tag = "menu_window_button",
                        )
                    }
                }

                // RIGHT: System Status Indicators + Control Center + Date/Time
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (!isCompactWidth) {
                        Icon(
                            imageVector = if (simulatedControls.bluetoothEnabled) {
                                Icons.Rounded.Bluetooth
                            } else {
                                Icons.Rounded.BluetoothDisabled
                            },
                            contentDescription = "Bluetooth indicator",
                            tint = glass.menuBarText.copy(alpha = if (simulatedControls.bluetoothEnabled) 0.92f else 0.45f),
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(15.dp),
                        )

                        Icon(
                            imageVector = if (systemStatus.mediaVolumePercent == 0) {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = "Volume ${systemStatus.mediaVolumePercent}%",
                            tint = glass.menuBarText.copy(alpha = 0.92f),
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(15.dp),
                        )
                    }

                    Icon(
                        imageVector = if (systemStatus.wifiConnected && simulatedControls.wifiEnabled) {
                            Icons.Rounded.Wifi
                        } else {
                            Icons.Rounded.WifiOff
                        },
                        contentDescription = systemStatus.wifiLabel,
                        tint = glass.menuBarText.copy(
                            alpha = if (systemStatus.wifiConnected && simulatedControls.wifiEnabled) 0.95f else 0.48f
                        ),
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(15.dp),
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(horizontal = 4.dp),
                    ) {
                        Text(
                            text = "${systemStatus.batteryPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp,
                            ),
                            color = glass.menuBarText,
                        )
                        Icon(
                            imageVector = if (systemStatus.isCharging) {
                                Icons.Rounded.BatteryChargingFull
                            } else {
                                Icons.Rounded.BatteryFull
                            },
                            contentDescription = "Battery ${systemStatus.batteryPercent}%",
                            tint = if (systemStatus.isCharging) Color(0xFF30D158) else glass.menuBarText,
                            modifier = Modifier.size(16.dp),
                        )
                    }

                    MenuBarChip(
                        selected = controlCenterOpen,
                        onClick = onControlCenterClick,
                        modifier = Modifier.testTag("control_center_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.control_center_description),
                            tint = glass.menuBarText,
                            modifier = Modifier.size(15.dp),
                        )
                    }

                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                        ),
                        color = glass.menuBarText,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = { onOpenApp(DesktopAppId.CALENDAR, null) })
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                }
            }
            HorizontalDivider(thickness = 0.7.dp, color = glass.menuBarBorder)
        }

        // Interactive Dropdown Menu Overlay
        AnimatedVisibility(
            visible = activeMenu != MenuDropdownType.NONE,
            enter = fadeIn(spring(stiffness = Spring.StiffnessHigh)) +
                scaleIn(initialScale = 0.94f, transformOrigin = TransformOrigin(0.1f, 0f)),
            exit = fadeOut(spring(stiffness = Spring.StiffnessHigh)) +
                scaleOut(targetScale = 0.94f, transformOrigin = TransformOrigin(0.1f, 0f)),
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = 42.dp, start = dropdownStartOffset(activeMenu, isCompactWidth)),
        ) {
            MacDropdownPanel(
                menu = activeMenu,
                darkMode = darkMode,
                showWidgets = showWidgets,
                dockMagnification = dockMagnification,
                onOpenApp = onOpenApp,
                onCycleWallpaper = onCycleWallpaper,
                onToggleDarkMode = onToggleDarkMode,
                onToggleWidgets = onToggleWidgets,
                onToggleDockMag = onToggleDockMag,
                onSnapWindow = onSnapWindow,
                onTileSideBySide = onTileSideBySide,
                onMinimizeAll = onMinimizeAll,
                onCloseAll = onCloseAll,
                onOpenHomeSettings = onOpenHomeSettings,
            )
        }
    }
}

private fun dropdownStartOffset(menu: MenuDropdownType, isCompact: Boolean): Dp {
    if (isCompact) return 10.dp
    return when (menu) {
        MenuDropdownType.BRAND -> 8.dp
        MenuDropdownType.FILE -> 112.dp
        MenuDropdownType.EDIT -> 158.dp
        MenuDropdownType.VIEW -> 206.dp
        MenuDropdownType.WINDOW -> 258.dp
        MenuDropdownType.HELP -> 322.dp
        MenuDropdownType.NONE -> 8.dp
    }
}

@Composable
private fun MenuBarChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val bg = if (selected) LocalMacGlass.current.accent.copy(alpha = 0.85f) else Color.Transparent
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun MenuBarTextButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    val glass = LocalMacGlass.current
    val bg = if (selected) glass.accent else Color.Transparent
    val fg = if (selected) Color.White else glass.menuBarText.copy(alpha = 0.94f)
    Box(
        modifier = Modifier
            .testTag(tag)
            .minimumInteractiveComponentSize()
            .height(28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 12.5.sp,
            ),
            color = fg,
            maxLines = 1,
        )
    }
}

@Composable
private fun MacDropdownPanel(
    menu: MenuDropdownType,
    darkMode: Boolean,
    showWidgets: Boolean,
    dockMagnification: Boolean,
    onOpenApp: (DesktopAppId, FinderSection?) -> Unit,
    onCycleWallpaper: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleWidgets: () -> Unit,
    onToggleDockMag: () -> Unit,
    onSnapWindow: (WindowSnapMode) -> Unit,
    onTileSideBySide: () -> Unit,
    onMinimizeAll: () -> Unit,
    onCloseAll: () -> Unit,
    onOpenHomeSettings: () -> Unit,
) {
    val glass = LocalMacGlass.current
    val shape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier
            .widthIn(min = 216.dp, max = 250.dp)
            .shadow(18.dp, shape, ambientColor = glass.windowShadow, spotColor = glass.windowShadow)
            .clip(shape)
            .background(glass.popoverSurface)
            .border(0.9.dp, glass.popoverBorder, shape)
            .padding(vertical = 6.dp, horizontal = 6.dp),
    ) {
        when (menu) {
            MenuDropdownType.BRAND -> {
                DropdownItem("About This Pad", onClick = { onOpenApp(DesktopAppId.ABOUT, null) })
                DropdownDivider()
                DropdownItem("System Settings…", onClick = { onOpenApp(DesktopAppId.SETTINGS, null) })
                DropdownItem("Activity Monitor", onClick = { onOpenApp(DesktopAppId.SYSTEM_MONITOR, null) })
                DropdownItem("Set Default Launcher…", onClick = onOpenHomeSettings, hasChevron = true)
                DropdownDivider()
                DropdownItem("Minimize All Windows", onClick = onMinimizeAll)
                DropdownItem("Close All Windows", onClick = onCloseAll)
            }
            MenuDropdownType.FILE -> {
                DropdownItem("New Finder Window", onClick = { onOpenApp(DesktopAppId.FINDER, FinderSection.RECENTS) })
                DropdownItem("New Note", onClick = { onOpenApp(DesktopAppId.NOTES, null) })
                DropdownDivider()
                DropdownItem("Open Downloads", onClick = { onOpenApp(DesktopAppId.FINDER, FinderSection.DOWNLOADS) })
                DropdownItem("Open Internal Storage", onClick = { onOpenApp(DesktopAppId.FINDER, FinderSection.STORAGE) })
                DropdownItem("Open Photos Library", onClick = { onOpenApp(DesktopAppId.GALLERY, null) })
            }
            MenuDropdownType.EDIT -> {
                DropdownItem("Open Notes Scratchpad", onClick = { onOpenApp(DesktopAppId.NOTES, null) })
                DropdownItem("Change Wallpaper", onClick = onCycleWallpaper)
                DropdownDivider()
                DropdownItem("Switch to ${if (darkMode) "Light" else "Dark"} Mode", onClick = onToggleDarkMode)
            }
            MenuDropdownType.VIEW -> {
                DropdownItem(
                    label = "Show Desktop Widgets",
                    checked = showWidgets,
                    onClick = onToggleWidgets,
                )
                DropdownItem(
                    label = "Dock Magnification",
                    checked = dockMagnification,
                    onClick = onToggleDockMag,
                )
                DropdownItem(
                    label = "Dark Appearance",
                    checked = darkMode,
                    onClick = onToggleDarkMode,
                )
                DropdownDivider()
                DropdownItem("Next Wallpaper", onClick = onCycleWallpaper)
                DropdownItem("Open Wallpapers", onClick = { onOpenApp(DesktopAppId.SETTINGS, null) })
            }
            MenuDropdownType.WINDOW -> {
                DropdownItem("Snap Left Half", onClick = { onSnapWindow(WindowSnapMode.LEFT_HALF) })
                DropdownItem("Snap Right Half", onClick = { onSnapWindow(WindowSnapMode.RIGHT_HALF) })
                DropdownItem("Center Window", onClick = { onSnapWindow(WindowSnapMode.CENTER) })
                DropdownItem("Maximize Active", onClick = { onSnapWindow(WindowSnapMode.MAXIMIZED) })
                DropdownDivider()
                DropdownItem("Tile Windows Side by Side", onClick = onTileSideBySide)
                DropdownItem("Minimize All", onClick = onMinimizeAll)
                DropdownItem("Close All", onClick = onCloseAll)
            }
            MenuDropdownType.HELP -> {
                DropdownItem("About PadOS Desktop", onClick = { onOpenApp(DesktopAppId.ABOUT, null) })
                DropdownItem("Window Tips & Guide", onClick = { onOpenApp(DesktopAppId.NOTES, null) })
                DropdownItem("Hardware & Display Specs", onClick = { onOpenApp(DesktopAppId.SYSTEM_MONITOR, null) })
            }
            MenuDropdownType.NONE -> Unit
        }
    }
}

@Composable
private fun DropdownItem(
    label: String,
    checked: Boolean? = null,
    hasChevron: Boolean = false,
    onClick: () -> Unit,
) {
    val glass = LocalMacGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (checked != null) {
            Box(modifier = Modifier.width(18.dp), contentAlignment = Alignment.CenterStart) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = glass.accent,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            color = glass.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (hasChevron) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = glass.textSecondary,
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

@Composable
private fun DropdownDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        thickness = 0.7.dp,
        color = LocalMacGlass.current.divider,
    )
}
