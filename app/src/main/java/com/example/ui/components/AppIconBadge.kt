package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.TabletMac
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.DesktopAppId

private data class AppBadgeStyle(
    val topColor: Color,
    val bottomColor: Color,
    val icon: ImageVector,
    val iconTint: Color = Color.White,
)

private fun badgeStyleFor(appId: DesktopAppId): AppBadgeStyle = when (appId) {
    DesktopAppId.CHROME -> AppBadgeStyle(
        topColor = Color(0xFF4BA6FF),
        bottomColor = Color(0xFF1F6FEB),
        icon = Icons.Rounded.Language,
    )
    DesktopAppId.FINDER -> AppBadgeStyle(
        topColor = Color(0xFF5DC1FF),
        bottomColor = Color(0xFF1677FF),
        icon = Icons.Rounded.FolderOpen,
    )
    DesktopAppId.SETTINGS -> AppBadgeStyle(
        topColor = Color(0xFF9AA3B5),
        bottomColor = Color(0xFF4D5566),
        icon = Icons.Rounded.Settings,
    )
    DesktopAppId.GALLERY -> AppBadgeStyle(
        topColor = Color(0xFFFF8A65),
        bottomColor = Color(0xFFE91E63),
        icon = Icons.Rounded.PhotoLibrary,
    )
    DesktopAppId.YOUTUBE -> AppBadgeStyle(
        topColor = Color(0xFFFF4D4F),
        bottomColor = Color(0xFFD91E2A),
        icon = Icons.Rounded.PlayArrow,
    )
    DesktopAppId.GMAIL -> AppBadgeStyle(
        topColor = Color(0xFF56CCF2),
        bottomColor = Color(0xFF2F80ED),
        icon = Icons.Rounded.Mail,
    )
    DesktopAppId.CALENDAR -> AppBadgeStyle(
        topColor = Color(0xFFFF6B6B),
        bottomColor = Color(0xFFC92A2A),
        icon = Icons.Rounded.CalendarMonth,
    )
    DesktopAppId.PLAY_STORE -> AppBadgeStyle(
        topColor = Color(0xFF2EC4B6),
        bottomColor = Color(0xFF0077B6),
        icon = Icons.Rounded.Shop,
    )
    DesktopAppId.MUSIC -> AppBadgeStyle(
        topColor = Color(0xFFFF5E8E),
        bottomColor = Color(0xFFC2185B),
        icon = Icons.Rounded.MusicNote,
    )
    DesktopAppId.CAMERA -> AppBadgeStyle(
        topColor = Color(0xFF64748B),
        bottomColor = Color(0xFF1E293B),
        icon = Icons.Rounded.CameraAlt,
    )
    DesktopAppId.NOTES -> AppBadgeStyle(
        topColor = Color(0xFFFFD84D),
        bottomColor = Color(0xFFF59E0B),
        icon = Icons.Rounded.EditNote,
        iconTint = Color(0xFF2D2300),
    )
    DesktopAppId.SYSTEM_MONITOR -> AppBadgeStyle(
        topColor = Color(0xFF818CF8),
        bottomColor = Color(0xFF4F46E5),
        icon = Icons.Rounded.Memory,
    )
    DesktopAppId.WEATHER -> AppBadgeStyle(
        topColor = Color(0xFF38BDF8),
        bottomColor = Color(0xFF0284C7),
        icon = Icons.Rounded.Cloud,
    )
    DesktopAppId.ABOUT -> AppBadgeStyle(
        topColor = Color(0xFF64748B),
        bottomColor = Color(0xFF334155),
        icon = Icons.Rounded.TabletMac,
    )
}

@Composable
fun AppIconBadge(
    appId: DesktopAppId,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
    elevated: Boolean = true,
) {
    val style = badgeStyleFor(appId)
    val corner = size * 0.24f
    val shape = RoundedCornerShape(corner)

    Box(
        modifier = modifier
            .size(size)
            .then(
                if (elevated) Modifier.shadow(elevation = 6.dp, shape = shape, clip = false) else Modifier
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(style.topColor, style.bottomColor),
                )
            )
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.08f)),
                ),
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle macOS glass sheen on top half
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.24f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.10f),
                        )
                    )
                )
        )
        Icon(
            imageVector = style.icon,
            contentDescription = appId.title,
            tint = style.iconTint,
            modifier = Modifier.size(size * 0.54f),
        )
    }
}
