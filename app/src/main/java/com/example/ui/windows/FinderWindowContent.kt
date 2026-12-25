package com.example.ui.windows

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.DesktopFileItem
import com.example.data.FileKind
import com.example.data.FinderSection
import com.example.data.FinderViewMode
import com.example.data.SampleCatalog
import com.example.ui.theme.LocalMacGlass
import com.example.ui.theme.MacBlue
import com.example.ui.theme.MacGreen
import com.example.ui.theme.MacOrange
import com.example.ui.theme.MacPink
import com.example.ui.theme.MacPurple

@Composable
fun FinderWindowContent(
    activeSection: FinderSection,
    viewMode: FinderViewMode,
    searchQuery: String,
    selectedFileId: String?,
    onSectionChange: (FinderSection) -> Unit,
    onViewModeChange: (FinderViewMode) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectFile: (String?) -> Unit,
    onLaunchPhotoPicker: () -> Unit,
) {
    val glass = LocalMacGlass.current

    val filteredFiles = remember(activeSection, searchQuery) {
        val base = when (activeSection) {
            FinderSection.RECENTS -> SampleCatalog.finderFiles.filter { it.kind != FileKind.FOLDER }
            else -> SampleCatalog.finderFiles.filter { it.section == activeSection }
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) base else base.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.path.contains(q, ignoreCase = true)
        }
    }

    val selectedFile = remember(selectedFileId, filteredFiles) {
        filteredFiles.firstOrNull { it.id == selectedFileId }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val showSidebar = maxWidth >= 500.dp

        Row(modifier = Modifier.fillMaxSize()) {
            // macOS Finder Sidebar
            if (showSidebar) {
                Column(
                    modifier = Modifier
                        .width(176.dp)
                        .fillMaxHeight()
                        .background(glass.windowSidebarSurface)
                        .padding(horizontal = 10.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "FAVORITES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                        ),
                        color = glass.textSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                    FinderSection.entries.forEach { section ->
                        val selected = section == activeSection
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) glass.accent.copy(alpha = 0.2f) else Color.Transparent
                                )
                                .clickable { onSectionChange(section) }
                                .testTag("finder_sidebar_${section.name.lowercase()}")
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            Icon(
                                imageVector = sectionIcon(section),
                                contentDescription = section.label,
                                tint = if (selected) glass.accent else glass.textSecondary,
                                modifier = Modifier.size(17.dp),
                            )
                            Text(
                                text = section.label,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                ),
                                color = if (selected) glass.textPrimary else glass.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    // Zero-permission Photo Picker shortcut
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(glass.tileSurface)
                            .border(0.6.dp, glass.windowBorder, RoundedCornerShape(10.dp))
                            .clickable(onClick = onLaunchPhotoPicker)
                            .padding(horizontal = 9.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = "Pick device photos",
                            tint = glass.accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Browse Photos",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = glass.textPrimary,
                            maxLines = 1,
                        )
                    }
                }
                VerticalDivider(thickness = 0.7.dp, color = glass.divider)
            }

            // Main Content Pane
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                // Finder Toolbar (breadcrumb + search + view toggle)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = activeSection.label,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = glass.textPrimary,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                "Search files",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search",
                                tint = glass.textSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = glass.textSecondary,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(color = glass.textPrimary),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = glass.accent,
                            unfocusedBorderColor = glass.windowBorder,
                            focusedContainerColor = glass.tileSurface,
                            unfocusedContainerColor = glass.tileSurface,
                        ),
                        modifier = Modifier
                            .width(if (showSidebar) 200.dp else 140.dp)
                            .height(48.dp)
                            .testTag("finder_search_input"),
                    )

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(glass.tileSurface)
                            .border(0.6.dp, glass.windowBorder, RoundedCornerShape(10.dp)),
                    ) {
                        IconButton(
                            onClick = { onViewModeChange(FinderViewMode.GRID) },
                            modifier = Modifier.testTag("finder_grid_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = "Grid view",
                                tint = if (viewMode == FinderViewMode.GRID) glass.accent else glass.textSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        IconButton(
                            onClick = { onViewModeChange(FinderViewMode.LIST) },
                            modifier = Modifier.testTag("finder_list_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.List,
                                contentDescription = "List view",
                                tint = if (viewMode == FinderViewMode.LIST) glass.accent else glass.textSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                // Compact section pills when narrow window hides sidebar
                if (!showSidebar) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            FinderSection.RECENTS,
                            FinderSection.DOWNLOADS,
                            FinderSection.DOCUMENTS,
                            FinderSection.IMAGES,
                        ).forEach { section ->
                            val selected = section == activeSection
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) glass.accent else glass.tileSurface)
                                    .clickable { onSectionChange(section) }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = section.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White else glass.textPrimary,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(thickness = 0.6.dp, color = glass.divider)

                // File list / grid
                Box(modifier = Modifier.weight(1f)) {
                    if (filteredFiles.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Folder,
                                contentDescription = null,
                                tint = glass.textSecondary.copy(alpha = 0.6f),
                                modifier = Modifier.size(40.dp),
                            )
                            Text(
                                text = "No matching items",
                                style = MaterialTheme.typography.titleSmall,
                                color = glass.textPrimary,
                            )
                            Text(
                                text = "Try clearing your search filter or picking another folder.",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary,
                            )
                        }
                    } else if (viewMode == FinderViewMode.GRID) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 112.dp),
                            contentPadding = PaddingValues(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(filteredFiles, key = { it.id }) { file ->
                                FileGridCard(
                                    file = file,
                                    selected = file.id == selectedFileId,
                                    onClick = { onSelectFile(file.id) },
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(filteredFiles, key = { it.id }) { file ->
                                FileListRow(
                                    file = file,
                                    selected = file.id == selectedFileId,
                                    onClick = { onSelectFile(file.id) },
                                )
                            }
                        }
                    }
                }

                // Inspector / Status Bar
                HorizontalDivider(thickness = 0.6.dp, color = glass.divider)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(glass.windowHeaderSurface.copy(alpha = 0.72f))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (selectedFile != null) {
                            "${selectedFile.name} • ${selectedFile.sizeLabel} • ${selectedFile.details}"
                        } else {
                            "${filteredFiles.size} sample items • Sample catalog (no broad storage access)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (selectedFile != null) {
                        Text(
                            text = selectedFile.modifiedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textSecondary.copy(alpha = 0.8f),
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FileGridCard(
    file: DesktopFileItem,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val glass = LocalMacGlass.current
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) glass.accent.copy(alpha = 0.18f) else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) glass.accent else Color.Transparent,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (file.previewRes != null) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(file.previewRes)
            } else null
            AsyncImage(
                model = file.previewRes,
                contentDescription = file.name,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(8.dp))
                    .border(0.6.dp, glass.windowBorder, RoundedCornerShape(8.dp)),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(kindColor(file.kind).copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = kindIcon(file.kind),
                    contentDescription = file.name,
                    tint = kindColor(file.kind),
                    modifier = Modifier.size(34.dp),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = file.name,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = glass.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        Text(
            text = file.sizeLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = glass.textSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun FileListRow(
    file: DesktopFileItem,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val glass = LocalMacGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) glass.accent.copy(alpha = 0.2f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = kindIcon(file.kind),
            contentDescription = null,
            tint = kindColor(file.kind),
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = file.name,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = glass.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.4f),
        )
        Text(
            text = file.modifiedLabel,
            style = MaterialTheme.typography.labelSmall,
            color = glass.textSecondary,
            maxLines = 1,
            modifier = Modifier.weight(0.9f),
        )
        Text(
            text = file.sizeLabel,
            style = MaterialTheme.typography.labelSmall,
            color = glass.textSecondary,
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier.width(66.dp),
        )
    }
}

private fun sectionIcon(section: FinderSection): ImageVector = when (section) {
    FinderSection.RECENTS -> Icons.Rounded.History
    FinderSection.DOWNLOADS -> Icons.Rounded.Download
    FinderSection.DOCUMENTS -> Icons.Rounded.Description
    FinderSection.IMAGES -> Icons.Rounded.Image
    FinderSection.VIDEOS -> Icons.Rounded.Movie
    FinderSection.STORAGE -> Icons.Rounded.Storage
}

private fun kindIcon(kind: FileKind): ImageVector = when (kind) {
    FileKind.FOLDER -> Icons.Rounded.Folder
    FileKind.IMAGE -> Icons.Rounded.Image
    FileKind.VIDEO -> Icons.Rounded.Movie
    FileKind.DOCUMENT -> Icons.Rounded.Description
    FileKind.AUDIO -> Icons.Rounded.MusicNote
    FileKind.ARCHIVE -> Icons.Rounded.Archive
}

private fun kindColor(kind: FileKind): Color = when (kind) {
    FileKind.FOLDER -> MacBlue
    FileKind.IMAGE -> MacPink
    FileKind.VIDEO -> MacPurple
    FileKind.DOCUMENT -> Color(0xFF60A5FA)
    FileKind.AUDIO -> MacGreen
    FileKind.ARCHIVE -> MacOrange
}
