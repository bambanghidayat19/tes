package com.example.ui.windows

import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.DesktopAppId
import com.example.data.LiveSystemStatus
import com.example.data.SampleCatalog
import com.example.data.WallpaperOption
import com.example.ui.components.AppIconBadge
import com.example.ui.theme.LocalMacGlass
import com.example.ui.theme.MacBlue
import com.example.ui.theme.MacGreen
import com.example.ui.theme.MacOrange
import com.example.ui.theme.MacPink
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun GalleryWindowContent(
    userPickedPhotoUris: List<Uri>,
    onPickPhotos: () -> Unit,
    onSetWallpaper: (WallpaperOption) -> Unit,
) {
    val glass = LocalMacGlass.current
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "Photos & Wallpapers",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = glass.textPrimary,
                )
                Text(
                    text = "Tap any wallpaper to apply it to your desktop",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textSecondary,
                )
            }
            Button(
                onClick = onPickPhotos,
                colors = ButtonDefaults.buttonColors(containerColor = glass.accent),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add Photos")
            }
        }
        HorizontalDivider(thickness = 0.6.dp, color = glass.divider)

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(userPickedPhotoUris, key = { it.toString() }) { uri ->
                AsyncImage(
                    model = uri,
                    contentDescription = "User selected photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(12.dp))
                        .border(0.8.dp, glass.windowBorder, RoundedCornerShape(12.dp)),
                )
            }
            items(WallpaperOption.entries, key = { it.id }) { wp ->
                val preview = if (LocalInspectionMode.current) painterResource(wp.drawableRes) else null
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(12.dp))
                        .border(0.8.dp, glass.windowBorder, RoundedCornerShape(12.dp))
                        .clickable { onSetWallpaper(wp) },
                ) {
                    AsyncImage(
                        model = wp.drawableRes,
                        contentDescription = wp.title,
                        placeholder = preview,
                        error = preview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = wp.title,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarWindowContent(currentTimeMillis: Long) {
    val glass = LocalMacGlass.current
    val cal = remember(currentTimeMillis / 60000L) {
        Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
    }
    val todayDay = cal.get(Calendar.DAY_OF_MONTH)
    var selectedDay by remember { mutableIntStateOf(todayDay) }
    val monthHeader = remember(currentTimeMillis / 60000L) {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(currentTimeMillis))
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = remember(currentTimeMillis / 60000L) {
        Calendar.getInstance().apply {
            timeInMillis = currentTimeMillis
            set(Calendar.DAY_OF_MONTH, 1)
        }.get(Calendar.DAY_OF_WEEK) - 1
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Month grid
        Column(modifier = Modifier.weight(1.3f)) {
            Text(
                text = monthHeader,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textPrimary,
            )
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { d ->
                    Text(
                        text = d,
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            val totalCells = firstDayOfWeek + daysInMonth
            val weeks = (totalCells + 6) / 7
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (w in 0 until weeks) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (dow in 0..6) {
                            val cellIdx = w * 7 + dow
                            val dayNum = cellIdx - firstDayOfWeek + 1
                            if (dayNum in 1..daysInMonth) {
                                val isToday = dayNum == todayDay
                                val isSelected = dayNum == selectedDay
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isToday -> MacPink
                                                isSelected -> glass.accent.copy(alpha = 0.25f)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .clickable { selectedDay = dayNum },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "$dayNum",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                                        ),
                                        color = if (isToday) Color.White else glass.textPrimary,
                                    )
                                }
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Sample Agenda panel
        Column(
            modifier = Modifier
                .weight(0.95f)
                .clip(RoundedCornerShape(14.dp))
                .background(glass.tileSurface)
                .border(0.7.dp, glass.windowBorder, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Schedule • Day $selectedDay",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textPrimary,
            )
            SampleCatalog.sampleAgenda.forEach { ev ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(glass.windowSurface.copy(alpha = 0.65f))
                        .padding(10.dp),
                ) {
                    Text(
                        text = "${ev.time}  •  ${ev.tag}",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.accent,
                    )
                    Text(
                        text = ev.title,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = glass.textPrimary,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = "Preview schedule entries",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = glass.textSecondary,
            )
        }
    }
}

@Composable
fun NotesWindowContent(
    text: String,
    onTextChange: (String) -> Unit,
) {
    val glass = LocalMacGlass.current
    Column(modifier = Modifier.fillMaxSize()) {
        TextField(
            value = text,
            onValueChange = onTextChange,
            placeholder = { Text("Start typing your note...") },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = glass.textPrimary,
                unfocusedTextColor = glass.textPrimary,
            ),
            textStyle = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(8.dp),
        )
        HorizontalDivider(thickness = 0.6.dp, color = glass.divider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Saved locally on device",
                style = MaterialTheme.typography.labelSmall,
                color = glass.textSecondary,
            )
            Text(
                text = "${text.length} chars",
                style = MaterialTheme.typography.labelSmall,
                color = glass.textSecondary,
            )
        }
    }
}

@Composable
fun SystemMonitorWindowContent(systemStatus: LiveSystemStatus) {
    val glass = LocalMacGlass.current
    val ramRatio = (systemStatus.usedRamGb / systemStatus.totalRamGb.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val storageRatio = (systemStatus.usedStorageGb / systemStatus.totalStorageGb.coerceAtLeast(1f)).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Live Hardware & Telemetry",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
        )

        MetricCard(
            icon = Icons.Rounded.Memory,
            accent = MacBlue,
            title = "Memory (RAM)",
            value = String.format(Locale.US, "%.1f GB / %.1f GB used", systemStatus.usedRamGb, systemStatus.totalRamGb),
            progress = ramRatio,
        )
        MetricCard(
            icon = Icons.Rounded.Storage,
            accent = MacOrange,
            title = "Internal Storage",
            value = String.format(Locale.US, "%.1f GB / %.1f GB used", systemStatus.usedStorageGb, systemStatus.totalStorageGb),
            progress = storageRatio,
        )
        MetricCard(
            icon = if (systemStatus.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
            accent = MacGreen,
            title = "Battery",
            value = "${systemStatus.batteryPercent}% • ${if (systemStatus.isCharging) "Charging" else "Discharging"} • ${systemStatus.batteryTempC}°C",
            progress = (systemStatus.batteryPercent / 100f).coerceIn(0f, 1f),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(glass.tileSurface)
                .border(0.7.dp, glass.windowBorder, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SpecRow("Device Model", systemStatus.deviceModel)
            SpecRow("Android Version", "Android ${systemStatus.androidVersion}")
            SpecRow("Display", "${systemStatus.resolutionText} @ ${systemStatus.refreshRateHz} Hz")
            SpecRow("CPU Architecture", "${systemStatus.cpuCores} cores (${systemStatus.cpuAbi})")
            SpecRow("Wi-Fi Status", systemStatus.wifiLabel)
        }
    }
}

@Composable
private fun MetricCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    title: String,
    value: String,
    progress: Float,
) {
    val glass = LocalMacGlass.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(glass.tileSurface)
            .border(0.7.dp, glass.windowBorder, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(19.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = glass.textPrimary,
                )
            }
            Text(text = value, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
        }
        LinearProgressIndicator(
            progress = { progress },
            color = accent,
            trackColor = glass.windowSurface,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
        )
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    val glass = LocalMacGlass.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
        )
    }
}

@Composable
fun WeatherWindowContent() {
    val glass = LocalMacGlass.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Jakarta",
            style = MaterialTheme.typography.headlineMedium,
            color = glass.textPrimary,
        )
        Icon(
            imageVector = Icons.Rounded.WbSunny,
            contentDescription = "Sunny",
            tint = MacOrange,
            modifier = Modifier.size(56.dp),
        )
        Text(
            text = "29°C",
            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Light),
            color = glass.textPrimary,
        )
        Text(
            text = "Partly Sunny  •  H: 32°  L: 24°",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textSecondary,
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            listOf("Now" to "29°", "15:00" to "31°", "18:00" to "28°", "21:00" to "26°").forEach { (hr, t) ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(glass.tileSurface)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(hr, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    Spacer(Modifier.height(4.dp))
                    Text(t, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = glass.textPrimary)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = "Static preview forecast (no location permission or weather API key configured).",
            style = MaterialTheme.typography.labelSmall,
            color = glass.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun MusicWindowContent(
    trackIndex: Int,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
) {
    val glass = LocalMacGlass.current
    val track = SampleCatalog.musicTracks[trackIndex % SampleCatalog.musicTracks.size]
    val pulse = rememberInfiniteTransition(label = "music_bars")
    val barAnim by pulse.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bar_height",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MacPink.copy(alpha = 0.25f))
                .border(1.dp, MacPink.copy(alpha = 0.5f), RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = "Album art",
                tint = MacPink,
                modifier = Modifier.size(50.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(track.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
        Text(track.artist, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)

        Spacer(Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.height(22.dp),
        ) {
            listOf(0.6f, 1.0f, 0.45f, 0.85f, 0.55f).forEachIndexed { i, factor ->
                val h = if (isPlaying) (6 + 16 * factor * (if (i % 2 == 0) barAnim else 1.25f - barAnim)).dp else 5.dp
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .height(h.coerceIn(4.dp, 22.dp))
                        .clip(RoundedCornerShape(50))
                        .background(MacPink)
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IconButton(onClick = onPrev) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = glass.textPrimary)
            }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MacPink)
                    .clickable(onClick = onTogglePlay),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
            IconButton(onClick = onNext) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = glass.textPrimary)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Preview player UI • Long-press Dock icon to launch YouTube Music",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = glass.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun AboutWindowContent(systemStatus: LiveSystemStatus) {
    val glass = LocalMacGlass.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AppIconBadge(appId = DesktopAppId.ABOUT, size = 76.dp, elevated = true)
        Spacer(Modifier.height(14.dp))
        Text(
            text = "PadOS Desktop",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = glass.textPrimary,
        )
        Text(
            text = "Version 1.0 • Sequoia-Inspired Experience",
            style = MaterialTheme.typography.bodySmall,
            color = glass.textSecondary,
        )
        Spacer(Modifier.height(18.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(glass.tileSurface)
                .border(0.7.dp, glass.windowBorder, RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SpecRow("Device", systemStatus.deviceModel)
            SpecRow("Display", "${systemStatus.resolutionText} • ${systemStatus.refreshRateHz} Hz")
            SpecRow("Memory", String.format(Locale.US, "%.1f GB RAM", systemStatus.totalRamGb))
            SpecRow("Storage", String.format(Locale.US, "%.0f GB Total", systemStatus.totalStorageGb))
            SpecRow("OS", "Android ${systemStatus.androidVersion}")
        }
    }
}

@Composable
fun CompanionAppWindowContent(
    appId: DesktopAppId,
    isInstalled: Boolean,
    onLaunchNative: () -> Unit,
) {
    val glass = LocalMacGlass.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AppIconBadge(appId = appId, size = 72.dp, elevated = true)
        Spacer(Modifier.height(14.dp))
        Text(
            text = appId.title,
            style = MaterialTheme.typography.headlineMedium,
            color = glass.textPrimary,
        )
        Text(
            text = appId.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = glass.textSecondary,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = if (isInstalled) {
                "${appId.title} is installed on this tablet. Open it directly in Android or keep this companion window handy."
            } else {
                "${appId.title} isn't installed on this device yet. Tap below to open via browser or Play Store fallback if available."
            },
            style = MaterialTheme.typography.bodySmall,
            color = glass.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onLaunchNative,
            colors = ButtonDefaults.buttonColors(containerColor = glass.accent),
            shape = RoundedCornerShape(12.dp),
        ) {
            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (isInstalled) "Launch ${appId.title}" else "Try Opening ${appId.title}")
        }
    }
}
