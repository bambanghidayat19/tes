package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DesktopAppId
import com.example.data.LiveSystemStatus
import com.example.ui.theme.LocalMacGlass
import com.example.ui.theme.MacBlue
import com.example.ui.theme.MacGreen
import com.example.ui.theme.MacOrange
import com.example.ui.theme.MacPink
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DesktopWidgetsCluster(
    currentTimeMillis: Long,
    systemStatus: LiveSystemStatus,
    isPortrait: Boolean,
    onOpenApp: (DesktopAppId) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isPortrait) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ClockWidget(
                    currentTimeMillis = currentTimeMillis,
                    onClick = { onOpenApp(DesktopAppId.CALENDAR) },
                    modifier = Modifier.weight(1f),
                )
                CalendarWidget(
                    currentTimeMillis = currentTimeMillis,
                    onClick = { onOpenApp(DesktopAppId.CALENDAR) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                WeatherWidget(
                    onClick = { onOpenApp(DesktopAppId.WEATHER) },
                    modifier = Modifier.weight(1f),
                )
                BatteryWidget(
                    systemStatus = systemStatus,
                    onClick = { onOpenApp(DesktopAppId.SYSTEM_MONITOR) },
                    modifier = Modifier.weight(1f),
                )
            }
            SystemInfoWidget(
                systemStatus = systemStatus,
                onClick = { onOpenApp(DesktopAppId.SYSTEM_MONITOR) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    } else {
        Column(
            modifier = modifier.width(344.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ClockWidget(
                currentTimeMillis = currentTimeMillis,
                onClick = { onOpenApp(DesktopAppId.CALENDAR) },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                CalendarWidget(
                    currentTimeMillis = currentTimeMillis,
                    onClick = { onOpenApp(DesktopAppId.CALENDAR) },
                    modifier = Modifier.weight(1f),
                )
                WeatherWidget(
                    onClick = { onOpenApp(DesktopAppId.WEATHER) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                BatteryWidget(
                    systemStatus = systemStatus,
                    onClick = { onOpenApp(DesktopAppId.SYSTEM_MONITOR) },
                    modifier = Modifier.weight(1f),
                )
                SystemInfoWidget(
                    systemStatus = systemStatus,
                    onClick = { onOpenApp(DesktopAppId.SYSTEM_MONITOR) },
                    modifier = Modifier.weight(1.2f),
                )
            }
        }
    }
}

@Composable
private fun GlassWidgetCard(
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val glass = LocalMacGlass.current
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .testTag(testTag)
            .shadow(14.dp, shape, ambientColor = glass.windowShadow, spotColor = glass.windowShadow)
            .clip(shape)
            .background(glass.widgetSurface)
            .border(0.9.dp, glass.widgetBorder, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        content()
    }
}

@Composable
private fun ClockWidget(
    currentTimeMillis: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalMacGlass.current
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFmt = remember { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()) }
    val timeStr = remember(currentTimeMillis / 10000L) { timeFmt.format(Date(currentTimeMillis)) }
    val dateStr = remember(currentTimeMillis / 60000L) { dateFmt.format(Date(currentTimeMillis)) }

    GlassWidgetCard(onClick = onClick, testTag = "widget_clock", modifier = modifier) {
        Column {
            Text(
                text = "DIGITAL CLOCK",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.1.sp,
                    fontSize = 10.sp,
                ),
                color = glass.textSecondary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = timeStr,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Light,
                    fontSize = 46.sp,
                    lineHeight = 50.sp,
                ),
                color = glass.textPrimary,
                maxLines = 1,
            )
            Text(
                text = dateStr,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = glass.textSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CalendarWidget(
    currentTimeMillis: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalMacGlass.current
    val dayNameFmt = remember { SimpleDateFormat("EEEE", Locale.getDefault()) }
    val monthFmt = remember { SimpleDateFormat("MMMM", Locale.getDefault()) }
    val dayNumFmt = remember { SimpleDateFormat("d", Locale.getDefault()) }
    val date = remember(currentTimeMillis / 60000L) { Date(currentTimeMillis) }

    GlassWidgetCard(onClick = onClick, testTag = "widget_calendar", modifier = modifier.height(132.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MacPink)
                )
                Text(
                    text = monthFmt.format(date).uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        fontSize = 10.sp,
                    ),
                    color = MacPink,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = dayNumFmt.format(date),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 42.sp,
                    lineHeight = 44.sp,
                ),
                color = glass.textPrimary,
            )
            Text(
                text = dayNameFmt.format(date),
                style = MaterialTheme.typography.bodySmall,
                color = glass.textSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WeatherWidget(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalMacGlass.current
    GlassWidgetCard(onClick = onClick, testTag = "widget_weather", modifier = modifier.height(132.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "JAKARTA",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.7.sp,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = glass.textSecondary,
                    maxLines = 1,
                )
                Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = "Weather",
                    tint = MacOrange,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "29°",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Light,
                    fontSize = 40.sp,
                    lineHeight = 42.sp,
                ),
                color = glass.textPrimary,
            )
            Text(
                text = "Partly Sunny • Preview",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = glass.textSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun BatteryWidget(
    systemStatus: LiveSystemStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalMacGlass.current
    val pct = systemStatus.batteryPercent.coerceIn(0, 100)
    val ringColor = if (pct > 20) MacGreen else MacOrange

    GlassWidgetCard(onClick = onClick, testTag = "widget_battery", modifier = modifier.height(126.dp)) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(46.dp)) {
                        val stroke = 5.dp.toPx()
                        val inset = stroke / 2f
                        drawArc(
                            color = glass.tileSurface,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = (pct / 100f) * 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                    }
                    Icon(
                        imageVector = if (systemStatus.isCharging) {
                            Icons.Rounded.BatteryChargingFull
                        } else {
                            Icons.Rounded.BatteryFull
                        },
                        contentDescription = "Battery",
                        tint = ringColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = glass.textPrimary,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (systemStatus.isCharging) "Charging • Live" else "Battery • Live",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = glass.textSecondary,
                maxLines = 1,
            )
            Text(
                text = "${systemStatus.batteryTempC}°C",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = glass.textSecondary.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun SystemInfoWidget(
    systemStatus: LiveSystemStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalMacGlass.current
    val ramRatio = (systemStatus.usedRamGb / systemStatus.totalRamGb.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val storageRatio = (systemStatus.usedStorageGb / systemStatus.totalStorageGb.coerceAtLeast(1f)).coerceIn(0f, 1f)

    GlassWidgetCard(onClick = onClick, testTag = "widget_system_info", modifier = modifier.height(126.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "SYSTEM",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.9.sp,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                    ),
                    color = glass.textSecondary,
                )
                Text(
                    text = "${systemStatus.refreshRateHz} Hz",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = glass.accent,
                )
            }

            // RAM meter
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Memory,
                            contentDescription = null,
                            tint = MacBlue,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "RAM",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = glass.textPrimary,
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "%.1f/%.0f GB", systemStatus.usedRamGb, systemStatus.totalRamGb),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = glass.textSecondary,
                    )
                }
                LinearProgressIndicator(
                    progress = { ramRatio },
                    color = MacBlue,
                    trackColor = glass.tileSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                )
            }

            // Storage meter
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = null,
                            tint = MacOrange,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "Storage",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = glass.textPrimary,
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "%.0f/%.0f GB", systemStatus.usedStorageGb, systemStatus.totalStorageGb),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = glass.textSecondary,
                    )
                }
                LinearProgressIndicator(
                    progress = { storageRatio },
                    color = MacOrange,
                    trackColor = glass.tileSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                )
            }
        }
    }
}
