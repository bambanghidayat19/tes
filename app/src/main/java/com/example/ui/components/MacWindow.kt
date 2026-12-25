package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Splitscreen
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.DesktopWindowState
import com.example.data.WindowSnapMode
import com.example.ui.theme.LocalMacGlass
import com.example.ui.theme.TrafficGreen
import com.example.ui.theme.TrafficGreenBorder
import com.example.ui.theme.TrafficRed
import com.example.ui.theme.TrafficRedBorder
import com.example.ui.theme.TrafficYellow
import com.example.ui.theme.TrafficYellowBorder
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MacWindowFrame(
    window: DesktopWindowState,
    isActive: Boolean,
    onFocus: () -> Unit,
    onClose: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onSnap: (WindowSnapMode) -> Unit,
    onDragMove: (Float, Float) -> Unit,
    onDragEnd: () -> Unit,
    onResize: (Float, Float) -> Unit,
    content: @Composable () -> Unit,
) {
    val glass = LocalMacGlass.current
    val density = LocalDensity.current
    var snapMenuExpanded by remember { mutableStateOf(false) }

    val cornerRadius by animateDpAsState(
        targetValue = if (window.isMaximized) 10.dp else 16.dp,
        animationSpec = spring(),
        label = "window_corner",
    )
    val shape = RoundedCornerShape(cornerRadius)
    val elevation by animateDpAsState(
        targetValue = if (isActive) 26.dp else 10.dp,
        animationSpec = spring(),
        label = "window_elevation",
    )

    Box(
        modifier = Modifier
            .zIndex(window.zIndex.toFloat())
            .offset {
                IntOffset(
                    x = (window.xDp * density.density).roundToInt(),
                    y = (window.yDp * density.density).roundToInt(),
                )
            }
            .width(window.widthDp.dp)
            .height(window.heightDp.dp)
            .shadow(elevation, shape, ambientColor = glass.windowShadow, spotColor = glass.windowShadow)
            .clip(shape)
            .background(glass.windowSurface)
            .border(
                width = if (isActive) 1.dp else 0.7.dp,
                color = if (isActive) glass.windowBorder else glass.divider,
                shape = shape,
            )
            .pointerInput(window.id) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.changes.any { it.pressed }) {
                            onFocus()
                        }
                    }
                }
            }
            .testTag("window_${window.appId.name.lowercase()}"),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Draggable macOS Title Bar with Traffic Lights
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(
                        if (isActive) glass.windowHeaderSurface else glass.windowHeaderSurface.copy(alpha = 0.78f)
                    )
                    .pointerInput(window.id, window.isMaximized) {
                        detectDragGestures(
                            onDragStart = { onFocus() },
                            onDragEnd = { onDragEnd() },
                            onDragCancel = { onDragEnd() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                onDragMove(
                                    dragAmount.x / density.density,
                                    dragAmount.y / density.density,
                                )
                            },
                        )
                    }
                    .combinedClickable(
                        onClick = { onFocus() },
                        onDoubleClick = { onToggleMaximize() },
                    )
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Traffic Lights: Red (Close), Yellow (Minimize), Green (Maximize)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((-14).dp),
                ) {
                    TrafficLightButton(
                        fill = if (isActive) TrafficRed else glass.textSecondary.copy(alpha = 0.4f),
                        border = if (isActive) TrafficRedBorder else Color.Transparent,
                        contentDescription = "Close ${window.title}",
                        testTag = "window_close_${window.appId.name.lowercase()}",
                        onClick = onClose,
                    )
                    TrafficLightButton(
                        fill = if (isActive) TrafficYellow else glass.textSecondary.copy(alpha = 0.4f),
                        border = if (isActive) TrafficYellowBorder else Color.Transparent,
                        contentDescription = "Minimize ${window.title}",
                        testTag = "window_minimize_${window.appId.name.lowercase()}",
                        onClick = onMinimize,
                    )
                    TrafficLightButton(
                        fill = if (isActive) TrafficGreen else glass.textSecondary.copy(alpha = 0.4f),
                        border = if (isActive) TrafficGreenBorder else Color.Transparent,
                        contentDescription = "Maximize ${window.title}",
                        testTag = "window_maximize_${window.appId.name.lowercase()}",
                        onClick = onToggleMaximize,
                    )
                }

                // Centered App Title
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    AppIconBadge(appId = window.appId, size = 18.dp, elevated = false)
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = window.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                        ),
                        color = if (isActive) glass.textPrimary else glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Snap / Tile Window Action Button
                Box {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { snapMenuExpanded = true }
                            .testTag("window_snap_${window.appId.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Splitscreen,
                            contentDescription = "Window snapping options",
                            tint = glass.textSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                    }

                    DropdownMenu(
                        expanded = snapMenuExpanded,
                        onDismissRequest = { snapMenuExpanded = false },
                        containerColor = glass.popoverSurface,
                    ) {
                        DropdownMenuItem(
                            text = { Text("Snap Left Half", color = glass.textPrimary) },
                            onClick = {
                                snapMenuExpanded = false
                                onSnap(WindowSnapMode.LEFT_HALF)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Snap Right Half", color = glass.textPrimary) },
                            onClick = {
                                snapMenuExpanded = false
                                onSnap(WindowSnapMode.RIGHT_HALF)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Top Left Quarter", color = glass.textPrimary) },
                            onClick = {
                                snapMenuExpanded = false
                                onSnap(WindowSnapMode.TOP_LEFT)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Top Right Quarter", color = glass.textPrimary) },
                            onClick = {
                                snapMenuExpanded = false
                                onSnap(WindowSnapMode.TOP_RIGHT)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Bottom Left Quarter", color = glass.textPrimary) },
                            onClick = {
                                snapMenuExpanded = false
                                onSnap(WindowSnapMode.BOTTOM_LEFT)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Bottom Right Quarter", color = glass.textPrimary) },
                            onClick = {
                                snapMenuExpanded = false
                                onSnap(WindowSnapMode.BOTTOM_RIGHT)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Center Window", color = glass.textPrimary) },
                            onClick = {
                                snapMenuExpanded = false
                                onSnap(WindowSnapMode.CENTER)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Maximize", color = glass.textPrimary) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Fullscreen,
                                    contentDescription = null,
                                    tint = glass.textSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            onClick = {
                                snapMenuExpanded = false
                                onSnap(WindowSnapMode.MAXIMIZED)
                            },
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 0.7.dp, color = glass.divider)

            // Window Body
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                content()
            }
        }

        // Bottom-Right Resize Grip Handle
        if (!window.isMaximized) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .minimumInteractiveComponentSize()
                    .size(26.dp)
                    .pointerInput(window.id) {
                        detectDragGestures(
                            onDragStart = { onFocus() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                onResize(
                                    dragAmount.x / density.density,
                                    dragAmount.y / density.density,
                                )
                            },
                        )
                    }
                    .testTag("window_resize_${window.appId.name.lowercase()}"),
                contentAlignment = Alignment.BottomEnd,
            ) {
                Icon(
                    imageVector = Icons.Rounded.DragIndicator,
                    contentDescription = "Resize window",
                    tint = glass.textSecondary.copy(alpha = 0.55f),
                    modifier = Modifier
                        .padding(3.dp)
                        .size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun TrafficLightButton(
    fill: Color,
    border: Color,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(30.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(13.dp)
                .clip(CircleShape)
                .background(fill)
                .border(0.7.dp, border, CircleShape)
        )
    }
}
