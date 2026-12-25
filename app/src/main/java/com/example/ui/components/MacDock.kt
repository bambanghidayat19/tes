package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.WebAsset
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DesktopAppId
import com.example.data.DesktopWindowState
import com.example.ui.theme.LocalMacGlass
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MacDock(
    dockApps: List<DesktopAppId>,
    openWindows: List<DesktopWindowState>,
    magnificationEnabled: Boolean,
    contextMenuApp: DesktopAppId?,
    isCompactWidth: Boolean,
    onAppTap: (DesktopAppId) -> Unit,
    onAppLongPress: (DesktopAppId) -> Unit,
    onLaunchNative: (DesktopAppId) -> Unit,
    onOpenInWindow: (DesktopAppId) -> Unit,
    onMinimizeApp: (DesktopAppId) -> Unit,
    onCloseApp: (DesktopAppId) -> Unit,
    onDismissContextMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalMacGlass.current
    var pointerX by remember { mutableStateOf<Float?>(null) }
    var dockWidthPx by remember { mutableStateOf(1f) }

    val baseIconSize = if (isCompactWidth) 44.dp else 52.dp
    val openAppSet = remember(openWindows) { openWindows.map { it.appId }.toSet() }
    val minimizedWindows = remember(openWindows) { openWindows.filter { it.isMinimized } }

    Column(
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = 8.dp, start = 10.dp, end = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Long-press context menu popover above the Dock
        AnimatedVisibility(
            visible = contextMenuApp != null,
            enter = fadeIn(spring(stiffness = Spring.StiffnessHigh)) +
                scaleIn(initialScale = 0.9f, transformOrigin = TransformOrigin(0.5f, 1f)),
            exit = fadeOut(spring(stiffness = Spring.StiffnessHigh)) +
                scaleOut(targetScale = 0.9f, transformOrigin = TransformOrigin(0.5f, 1f)),
        ) {
            if (contextMenuApp != null) {
                val isOpen = openAppSet.contains(contextMenuApp)
                DockContextMenuCard(
                    appId = contextMenuApp,
                    isOpen = isOpen,
                    onOpenWindow = {
                        onDismissContextMenu()
                        onOpenInWindow(contextMenuApp)
                    },
                    onLaunchNative = {
                        onDismissContextMenu()
                        onLaunchNative(contextMenuApp)
                    },
                    onMinimize = {
                        onDismissContextMenu()
                        onMinimizeApp(contextMenuApp)
                    },
                    onClose = {
                        onDismissContextMenu()
                        onCloseApp(contextMenuApp)
                    },
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Main Translucent Dock Bar
        val dockShape = RoundedCornerShape(24.dp)
        Box(
            modifier = Modifier
                .shadow(20.dp, dockShape, ambientColor = glass.windowShadow, spotColor = glass.windowShadow)
                .clip(dockShape)
                .background(glass.dockSurface)
                .border(1.dp, glass.dockBorder, dockShape)
                .onSizeChanged { dockWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(magnificationEnabled) {
                    if (!magnificationEnabled) return@pointerInput
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            when (event.type) {
                                PointerEventType.Move,
                                PointerEventType.Enter,
                                PointerEventType.Press -> {
                                    pointerX = event.changes.firstOrNull()?.position?.x
                                }
                                PointerEventType.Exit,
                                PointerEventType.Release -> {
                                    pointerX = null
                                }
                            }
                        }
                    }
                }
                .pointerInput(magnificationEnabled) {
                    if (!magnificationEnabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragEnd = { pointerX = null },
                        onDragCancel = { pointerX = null },
                        onHorizontalDrag = { change, _ ->
                            pointerX = change.position.x
                        },
                    )
                }
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(if (isCompactWidth) 8.dp else 12.dp),
            ) {
                val totalItems = dockApps.size
                dockApps.forEachIndexed { index, appId ->
                    val itemCenterFraction = (index + 0.5f) / totalItems.toFloat()
                    val pointerFraction = pointerX?.let { (it / dockWidthPx).coerceIn(0f, 1f) }
                    val distance = pointerFraction?.let { abs(it - itemCenterFraction) } ?: 1f

                    val targetScale = if (magnificationEnabled && pointerX != null && distance < 0.22f) {
                        1f + (1f - (distance / 0.22f)) * 0.34f
                    } else {
                        1f
                    }
                    val targetLiftDp = if (magnificationEnabled && pointerX != null && distance < 0.22f) {
                        -(1f - (distance / 0.22f)) * 12f
                    } else {
                        0f
                    }

                    val scale by animateFloatAsState(
                        targetValue = targetScale,
                        animationSpec = spring(
                            dampingRatio = 0.65f,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                        label = "dock_scale_${appId.name}",
                    )
                    val lift by animateFloatAsState(
                        targetValue = targetLiftDp,
                        animationSpec = spring(
                            dampingRatio = 0.65f,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                        label = "dock_lift_${appId.name}",
                    )

                    val isOpen = openAppSet.contains(appId)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .testTag("dock_item_${appId.name.lowercase()}")
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationY = lift * density
                                transformOrigin = TransformOrigin(0.5f, 1f)
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .combinedClickable(
                                onClick = { onAppTap(appId) },
                                onLongClick = { onAppLongPress(appId) },
                            )
                            .padding(horizontal = 2.dp, vertical = 1.dp),
                    ) {
                        // Label tooltip while hovering/magnifying
                        if (magnificationEnabled && pointerX != null && distance < 0.08f) {
                            Box(
                                modifier = Modifier
                                    .padding(bottom = 4.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(glass.popoverSurface)
                                    .border(0.6.dp, glass.popoverBorder, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = appId.title,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = glass.textPrimary,
                                    maxLines = 1,
                                )
                            }
                        }

                        AppIconBadge(appId = appId, size = baseIconSize, elevated = true)
                        Spacer(Modifier.height(4.dp))
                        // Active running indicator dot
                        Box(
                            modifier = Modifier
                                .size(if (isOpen) 5.dp else 4.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isOpen) glass.menuBarText.copy(alpha = 0.92f) else Color.Transparent
                                )
                        )
                    }
                }

                // Divider + Minimized / Utility tray inside Dock
                if (minimizedWindows.isNotEmpty() || !isCompactWidth) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 8.dp, start = 2.dp, end = 2.dp)
                            .width(1.dp)
                            .height(baseIconSize * 0.72f)
                            .background(glass.dockBorder)
                    )

                    if (!isCompactWidth && openAppSet.none { it == DesktopAppId.NOTES }) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .testTag("dock_item_notes")
                                .clip(RoundedCornerShape(14.dp))
                                .combinedClickable(
                                    onClick = { onAppTap(DesktopAppId.NOTES) },
                                    onLongClick = { onAppLongPress(DesktopAppId.NOTES) },
                                )
                                .padding(horizontal = 2.dp, vertical = 1.dp),
                        ) {
                            AppIconBadge(appId = DesktopAppId.NOTES, size = baseIconSize, elevated = true)
                            Spacer(Modifier.height(4.dp))
                            Box(modifier = Modifier.size(4.dp))
                        }
                    }

                    minimizedWindows.forEach { win ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .testTag("dock_restore_${win.appId.name.lowercase()}")
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenInWindow(win.appId) }
                                .padding(horizontal = 2.dp, vertical = 1.dp),
                        ) {
                            AppIconBadge(
                                appId = win.appId,
                                size = baseIconSize * 0.92f,
                                elevated = false,
                                modifier = Modifier.graphicsLayer { alpha = 0.85f },
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(glass.accent)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockContextMenuCard(
    appId: DesktopAppId,
    isOpen: Boolean,
    onOpenWindow: () -> Unit,
    onLaunchNative: () -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit,
) {
    val glass = LocalMacGlass.current
    val shape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier
            .width(220.dp)
            .shadow(18.dp, shape, ambientColor = glass.windowShadow, spotColor = glass.windowShadow)
            .clip(shape)
            .background(glass.popoverSurface)
            .border(0.9.dp, glass.popoverBorder, shape)
            .padding(6.dp),
    ) {
        Text(
            text = appId.title,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = glass.textPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
        HorizontalDivider(color = glass.divider, thickness = 0.7.dp)
        Spacer(Modifier.height(4.dp))

        ContextMenuRow(
            icon = Icons.Rounded.WebAsset,
            label = "Open in PadOS Window",
            onClick = onOpenWindow,
        )
        if (appId.androidPackage != null || appId.fallbackAction != null) {
            ContextMenuRow(
                icon = Icons.Rounded.OpenInNew,
                label = "Launch Android App",
                onClick = onLaunchNative,
            )
        }
        if (isOpen) {
            ContextMenuRow(
                icon = Icons.Rounded.Minimize,
                label = "Minimize Window",
                onClick = onMinimize,
            )
            ContextMenuRow(
                icon = Icons.Rounded.Close,
                label = "Close Window",
                onClick = onClose,
            )
        }
    }
}

@Composable
private fun ContextMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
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
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = glass.textPrimary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
            color = glass.textPrimary,
            maxLines = 1,
        )
    }
}
