package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DesktopShortcut
import com.example.ui.theme.LocalMacGlass

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesktopIconsGrid(
    shortcuts: List<DesktopShortcut>,
    selectedShortcutId: String?,
    showLabels: Boolean,
    isPortrait: Boolean,
    onSelect: (DesktopShortcut) -> Unit,
    onOpen: (DesktopShortcut) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalMacGlass.current

    if (isPortrait) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            shortcuts.take(4).forEach { shortcut ->
                DesktopShortcutItem(
                    shortcut = shortcut,
                    selected = shortcut.id == selectedShortcutId,
                    showLabel = showLabels,
                    labelShadow = glass.desktopLabelShadow,
                    accent = glass.accent,
                    onClick = {
                        onSelect(shortcut)
                        onOpen(shortcut)
                    },
                    onDoubleClick = { onOpen(shortcut) },
                )
            }
        }
    } else {
        // Right-side macOS grid (2 columns of icons)
        val rows = shortcuts.chunked(2)
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.End,
        ) {
            rows.forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { shortcut ->
                        DesktopShortcutItem(
                            shortcut = shortcut,
                            selected = shortcut.id == selectedShortcutId,
                            showLabel = showLabels,
                            labelShadow = glass.desktopLabelShadow,
                            accent = glass.accent,
                            onClick = {
                                if (shortcut.id == selectedShortcutId) {
                                    onOpen(shortcut)
                                } else {
                                    onSelect(shortcut)
                                }
                            },
                            onDoubleClick = { onOpen(shortcut) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DesktopShortcutItem(
    shortcut: DesktopShortcut,
    selected: Boolean,
    showLabel: Boolean,
    labelShadow: Color,
    accent: Color,
    onClick: () -> Unit,
    onDoubleClick: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .testTag("desktop_icon_${shortcut.id}")
            .width(86.dp)
            .clip(shape)
            .background(if (selected) accent.copy(alpha = 0.28f) else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) Color.White.copy(alpha = 0.55f) else Color.Transparent,
                shape = shape,
            )
            .combinedClickable(
                onClick = onClick,
                onDoubleClick = onDoubleClick,
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppIconBadge(appId = shortcut.appId, size = 50.dp, elevated = true)
        if (showLabel) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = shortcut.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                    shadow = Shadow(
                        color = labelShadow,
                        offset = Offset(0f, 1.5f),
                        blurRadius = 4f,
                    ),
                ),
                color = Color.White,
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
