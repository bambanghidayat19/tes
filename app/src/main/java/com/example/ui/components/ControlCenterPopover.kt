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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LiveSystemStatus
import com.example.data.SimulatedControls
import com.example.ui.theme.LocalMacGlass
import com.example.ui.theme.MacGreen
import com.example.ui.theme.MacOrange
import com.example.ui.theme.MacPurple
import kotlin.math.roundToInt

@Composable
fun ControlCenterPopover(
    visible: Boolean,
    darkMode: Boolean,
    systemStatus: LiveSystemStatus,
    simulatedControls: SimulatedControls,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleAirDrop: () -> Unit,
    onToggleFocus: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenWifiSettings: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalMacGlass.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
            scaleIn(initialScale = 0.92f, transformOrigin = TransformOrigin(0.95f, 0f)),
        exit = fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
            scaleOut(targetScale = 0.92f, transformOrigin = TransformOrigin(0.95f, 0f)),
        modifier = modifier,
    ) {
        val outerShape = RoundedCornerShape(20.dp)
        Column(
            modifier = Modifier
                .width(336.dp)
                .shadow(24.dp, outerShape, ambientColor = glass.windowShadow, spotColor = glass.windowShadow)
                .clip(outerShape)
                .background(glass.popoverSurface)
                .border(1.dp, glass.popoverBorder, outerShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Honest status chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Control Center",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = glass.textPrimary,
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MacOrange.copy(alpha = 0.2f))
                        .border(0.6.dp, MacOrange.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = stringResource(R.string.simulated_badge),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (glass.isDark) Color(0xFFFFC15E) else Color(0xFF9A5600),
                    )
                }
            }

            // Connectivity + Focus/Appearance grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Left Connectivity Card
                ControlCard(modifier = Modifier.weight(1f)) {
                    ConnectivityTile(
                        icon = Icons.Rounded.Wifi,
                        title = "Wi-Fi",
                        subtitle = if (simulatedControls.wifiEnabled) systemStatus.wifiLabel else "Simulated Off",
                        active = simulatedControls.wifiEnabled,
                        activeColor = glass.accent,
                        onClick = onToggleWifi,
                        testTag = "cc_wifi_toggle",
                    )
                    Spacer(Modifier.height(8.dp))
                    ConnectivityTile(
                        icon = Icons.Rounded.Bluetooth,
                        title = "Bluetooth",
                        subtitle = if (simulatedControls.bluetoothEnabled) "Simulated On" else "Simulated Off",
                        active = simulatedControls.bluetoothEnabled,
                        activeColor = glass.accent,
                        onClick = onToggleBluetooth,
                        testTag = "cc_bluetooth_toggle",
                    )
                    Spacer(Modifier.height(8.dp))
                    ConnectivityTile(
                        icon = Icons.Rounded.Share,
                        title = "Quick Share",
                        subtitle = if (simulatedControls.airDropMode) "Contacts" else "Off",
                        active = simulatedControls.airDropMode,
                        activeColor = glass.accent,
                        onClick = onToggleAirDrop,
                        testTag = "cc_airdrop_toggle",
                    )
                }

                // Right Column: Focus + Dark Mode
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ControlCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onToggleFocus)
                            .testTag("cc_focus_toggle"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (simulatedControls.focusMode) MacPurple else glass.tileSurface
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NightsStay,
                                    contentDescription = "Focus Mode",
                                    tint = if (simulatedControls.focusMode) Color.White else glass.textPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = "Focus",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = glass.textPrimary,
                                )
                                Text(
                                    text = if (simulatedControls.focusMode) "Do Not Disturb" else "Off",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = glass.textSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    ControlCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onToggleDarkMode)
                            .testTag("cc_darkmode_toggle"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (darkMode) glass.accent else MacOrange),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (darkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                    contentDescription = "Appearance Mode",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = if (darkMode) "Dark Mode" else "Light Mode",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = glass.textPrimary,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "Theme active",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = glass.textSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // Brightness Slider
            ControlCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BrightnessHigh,
                            contentDescription = "Brightness",
                            tint = glass.textPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Display Brightness",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = glass.textPrimary,
                        )
                    }
                    Text(
                        text = "${(simulatedControls.brightness * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary,
                    )
                }
                Slider(
                    value = simulatedControls.brightness,
                    onValueChange = onBrightnessChange,
                    valueRange = 0.15f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = glass.accent,
                        inactiveTrackColor = glass.tileSurface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .testTag("cc_brightness_slider"),
                )
            }

            // Volume Slider (Real AudioManager where permitted)
            ControlCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Sound",
                            tint = glass.textPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Sound (Media)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = glass.textPrimary,
                        )
                    }
                    Text(
                        text = "${(simulatedControls.volume * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary,
                    )
                }
                Slider(
                    value = simulatedControls.volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = glass.accent,
                        inactiveTrackColor = glass.tileSurface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .testTag("cc_volume_slider"),
                )
            }

            // Real Battery Info Card
            ControlCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (systemStatus.isCharging) {
                                Icons.Rounded.BatteryChargingFull
                            } else {
                                Icons.Rounded.BatteryFull
                            },
                            contentDescription = "Battery",
                            tint = if (systemStatus.batteryPercent > 20) MacGreen else MacOrange,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text(
                                text = "Battery • ${systemStatus.batteryPercent}%",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = glass.textPrimary,
                            )
                            Text(
                                text = if (systemStatus.isCharging) {
                                    "Charging • ${systemStatus.batteryTempC}°C"
                                } else {
                                    "Discharging • ${systemStatus.batteryTempC}°C"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = glass.textSecondary,
                            )
                        }
                    }
                    Text(
                        text = "Live",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MacGreen,
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (systemStatus.batteryPercent / 100f).coerceIn(0f, 1f) },
                    color = if (systemStatus.batteryPercent > 20) MacGreen else MacOrange,
                    trackColor = glass.tileSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                )
            }

            // Honest notice + shortcuts to real Android system settings
            Text(
                text = stringResource(R.string.simulated_notice),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, lineHeight = 14.sp),
                color = glass.textSecondary,
                modifier = Modifier.padding(horizontal = 2.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SystemShortcutChip(
                    label = "Android Wi-Fi",
                    onClick = onOpenWifiSettings,
                    modifier = Modifier.weight(1f),
                )
                SystemShortcutChip(
                    label = "Bluetooth",
                    onClick = onOpenBluetoothSettings,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ControlCard(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    val glass = LocalMacGlass.current
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(glass.tileSurface)
            .border(0.7.dp, glass.windowBorder, shape)
            .padding(10.dp),
        content = content,
    )
}

@Composable
private fun ConnectivityTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    val glass = LocalMacGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(if (active) activeColor else glass.tileSurface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (active) Color.White else glass.textPrimary,
                modifier = Modifier.size(16.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                color = glass.textPrimary,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = glass.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SystemShortcutChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalMacGlass.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(glass.tileSurface)
            .border(0.7.dp, glass.windowBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = glass.textPrimary,
            maxLines = 1,
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Rounded.OpenInNew,
            contentDescription = null,
            tint = glass.textSecondary,
            modifier = Modifier.size(12.dp),
        )
    }
}
