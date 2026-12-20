package com.drdisagree.inventor.tech.cloud.drive.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramConnectionState
import com.drdisagree.inventor.tech.cloud.drive.domain.model.DriveFile
import com.drdisagree.inventor.tech.cloud.drive.domain.model.DriveFolder
import com.drdisagree.inventor.tech.cloud.drive.domain.model.FileCategory
import com.drdisagree.inventor.tech.cloud.drive.domain.model.FileSortField
import com.drdisagree.inventor.tech.cloud.drive.domain.model.SortDirection
import com.drdisagree.inventor.tech.cloud.drive.domain.model.StorageSlice
import com.drdisagree.inventor.tech.cloud.drive.domain.model.TransferTask
import com.drdisagree.inventor.tech.cloud.drive.domain.model.TransferType
import com.drdisagree.inventor.tech.cloud.drive.presentation.common.CollectSnackbarMessages
import com.drdisagree.inventor.tech.cloud.drive.presentation.common.Formatters
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.BottomBarSnackbarHost
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.FolderGlyph
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.VerticalScrollbar
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.chartColor
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.iconFor
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.label
import com.drdisagree.inventor.tech.cloud.drive.presentation.preview.PreviewSequence
import com.drdisagree.inventor.tech.cloud.drive.presentation.theme.DashboardTokens
import com.drdisagree.inventor.tech.cloud.drive.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun DesktopDashboard(
    state: HomeUiState,
    folders: List<DriveFolder>?,
    onOpenAllFiles: () -> Unit,
    onOpenFolder: (String) -> Unit,
    onOpenFile: (String, PreviewSequence) -> Unit,
    onDownload: (String) -> Unit,
    onOpenTransfers: () -> Unit,
    onOpenChannels: () -> Unit,
    onLock: () -> Unit,
    snackbarHost: @Composable () -> Unit,
    details: @Composable () -> Unit,
    completedTransfers: List<TransferTask> = emptyList(),
    onOpenRecent: (() -> Unit)? = null,
    onOpenCategory: ((FileCategory) -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.background.luminance() < 0.5f
    val listState = rememberLazyListState()
    val hasStorage = state.storage.any { it.totalBytes > 0 }
    val storageSlices = remember(state.storage) {
        state.storage.filter { it.totalBytes > 0 }.sortedByDescending { it.totalBytes }
    }
    val quickFolders = remember(state.favoriteFolders, folders) {
        (state.favoriteFolders + folders.orEmpty()).distinctBy { it.id }.take(6)
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background)) {
        val wide = maxWidth >= 900.dp
        val inset = if (maxWidth >= 680.dp) 28.dp else 16.dp
        val metricColumns = if (maxWidth >= 760.dp) 4 else 2

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(
                start = inset,
                end = inset,
                top = 20.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item("header") {
                Box(Modifier.fillMaxWidth().widthIn(max = 1640.dp)) {
                    DashboardHeader(
                        state = state,
                        dark = dark,
                        onOpenChannels = onOpenChannels,
                        onLock = onLock
                    )
                }
            }

            if (state.offline || state.failedTransferCount > 0 || state.failedCount > 0) {
                item("attention") {
                    Box(Modifier.fillMaxWidth().widthIn(max = 1640.dp)) {
                        AttentionStrip(
                            state = state,
                            dark = dark,
                            onOpenTransfers = onOpenTransfers,
                            onOpenChannels = onOpenChannels
                        )
                    }
                }
            }

            item("kpi-strip") {
                val metrics = listOf(
                    DriveMetric(
                        label = Res.string.desktop_total_files,
                        value = state.totalFiles.toString().takeUnless { state.loading },
                        baseline = Res.string.desktop_metric_indexed,
                        icon = Icons.AutoMirrored.Outlined.InsertDriveFile,
                        highlight = false,
                        open = onOpenAllFiles
                    ),
                    DriveMetric(
                        label = Res.string.desktop_storage_used,
                        value = Formatters.bytes(state.remoteBytes).takeUnless { state.loading },
                        baseline = Res.string.desktop_metric_in_cloud,
                        icon = Icons.Outlined.CloudQueue,
                        highlight = false,
                        open = onOpenChannels
                    ),
                    DriveMetric(
                        label = Res.string.desktop_drive_folders,
                        value = folders?.size?.toString(),
                        baseline = Res.string.desktop_metric_root,
                        icon = Icons.Outlined.Folder,
                        highlight = false,
                        open = onOpenAllFiles
                    ),
                    DriveMetric(
                        label = Res.string.desktop_active_transfers,
                        value = state.activeTransferCount.toString().takeUnless { state.loading },
                        baseline = if (state.activeTransferCount > 0) {
                            Res.string.desktop_metric_queue
                        } else {
                            Res.string.desktop_metric_idle
                        },
                        icon = Icons.Outlined.SwapVert,
                        highlight = state.activeTransferCount > 0,
                        open = onOpenTransfers
                    )
                )
                Box(Modifier.fillMaxWidth().widthIn(max = 1640.dp)) {
                    KpiStripCard(
                        metrics = metrics,
                        columns = metricColumns,
                        dark = dark
                    )
                }
            }

            if (wide && state.showRecentSection) {
                item("workspace-grid") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 1640.dp)
                            .height(androidx.compose.foundation.layout.IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        QuickAccessPanel(
                            folders = folders,
                            quickFolders = quickFolders,
                            dark = dark,
                            onOpenAllFiles = onOpenAllFiles,
                            onOpenFolder = onOpenFolder,
                            modifier = Modifier.weight(0.45f).fillMaxHeight()
                        )
                        RecentFilesPanel(
                            state = state,
                            dark = dark,
                            onOpenRecent = onOpenRecent,
                            onOpenFile = onOpenFile,
                            onDownload = onDownload,
                            modifier = Modifier.weight(0.55f).fillMaxHeight()
                        )
                    }
                }
            } else {
                item("quick-access") {
                    Box(Modifier.fillMaxWidth().widthIn(max = 1640.dp)) {
                        QuickAccessPanel(
                            folders = folders,
                            quickFolders = quickFolders,
                            dark = dark,
                            onOpenAllFiles = onOpenAllFiles,
                            onOpenFolder = onOpenFolder,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                if (state.showRecentSection) {
                    item("recent-files") {
                        Box(Modifier.fillMaxWidth().widthIn(max = 1640.dp)) {
                            RecentFilesPanel(
                                state = state,
                                dark = dark,
                                onOpenRecent = onOpenRecent,
                                onOpenFile = onOpenFile,
                                onDownload = onDownload,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            if (hasStorage || completedTransfers.isNotEmpty()) {
                item("insights-row") {
                    val modifier = Modifier.fillMaxWidth().widthIn(max = 1640.dp)
                    if (wide && hasStorage && completedTransfers.isNotEmpty()) {
                        Row(
                            modifier = modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            StorageBreakdownPanel(
                                totalBytes = state.remoteBytes,
                                slices = storageSlices,
                                dark = dark,
                                onOpenCategory = onOpenCategory,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                            RecentTransfersPanel(
                                transfers = completedTransfers,
                                dark = dark,
                                onOpenTransfers = onOpenTransfers,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                        }
                    } else {
                        Column(
                            modifier = modifier,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (hasStorage) {
                                StorageBreakdownPanel(
                                    totalBytes = state.remoteBytes,
                                    slices = storageSlices,
                                    dark = dark,
                                    onOpenCategory = onOpenCategory,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (completedTransfers.isNotEmpty()) {
                                RecentTransfersPanel(
                                    transfers = completedTransfers,
                                    dark = dark,
                                    onOpenTransfers = onOpenTransfers,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            if (!state.loading) {
                item("details") {
                    Column(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 1640.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        content = { details() }
                    )
                }
            }
        }
        VerticalScrollbar(listState, PaddingValues(vertical = 8.dp))
        Box(Modifier.align(Alignment.BottomCenter)) { snackbarHost() }
    }
}

@Composable
private fun DashboardHeader(
    state: HomeUiState,
    dark: Boolean,
    onOpenChannels: () -> Unit,
    onLock: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.desktop_company_drive),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.4).sp
                ),
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = state.activeChannel?.title ?: stringResource(Res.string.desktop_welcome),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        val statusLabel = stringResource(
            when {
                state.offline -> Res.string.home_status_offline
                state.connection == TelegramConnectionState.READY -> Res.string.home_status_connected
                state.connection == TelegramConnectionState.CONNECTING -> Res.string.home_status_connecting
                state.connection == TelegramConnectionState.UPDATING -> Res.string.home_status_syncing
                else -> Res.string.home_status_offline
            }
        )
        val dotColor = when {
            state.offline || state.connection == TelegramConnectionState.WAITING_FOR_NETWORK ->
                DashboardTokens.warn(dark)
            state.connection == TelegramConnectionState.READY -> DashboardTokens.live(dark)
            else -> DashboardTokens.accent(dark)
        }
        Surface(
            onClick = onOpenChannels,
            shape = RoundedCornerShape(999.dp),
            color = DashboardTokens.card(dark),
            border = BorderStroke(1.dp, colors.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = DashboardTokens.ink2(dark),
                    maxLines = 1
                )
            }
        }
        if (state.appLockEnabled) {
            Surface(
                onClick = onLock,
                shape = MaterialTheme.shapes.small,
                color = DashboardTokens.card(dark),
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Outlined.Lock,
                        contentDescription = stringResource(Res.string.home_lock_app),
                        modifier = Modifier.size(16.dp),
                        tint = DashboardTokens.ink2(dark)
                    )
                }
            }
        }
    }
}

@Composable
private fun AttentionStrip(
    state: HomeUiState,
    dark: Boolean,
    onOpenTransfers: () -> Unit,
    onOpenChannels: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (state.failedTransferCount > 0) {
            AttentionChip(
                icon = Icons.Outlined.ErrorOutline,
                text = stringResource(Res.string.desktop_failed_transfers_count, state.failedTransferCount),
                tint = DashboardTokens.down(dark),
                dark = dark,
                onClick = onOpenTransfers
            )
        }
        if (state.failedCount > 0) {
            AttentionChip(
                icon = Icons.Outlined.ErrorOutline,
                text = stringResource(Res.string.desktop_failed_backups_count, state.failedCount),
                tint = DashboardTokens.warn(dark),
                dark = dark,
                onClick = onOpenTransfers
            )
        }
        if (state.offline) {
            AttentionChip(
                icon = Icons.Outlined.CloudOff,
                text = stringResource(Res.string.desktop_drive_offline),
                tint = DashboardTokens.warn(dark),
                dark = dark,
                onClick = onOpenChannels
            )
        }
    }
}

@Composable
private fun AttentionChip(
    icon: ImageVector,
    text: String,
    tint: Color,
    dark: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = tint.copy(alpha = if (dark) 0.16f else 0.10f),
        border = BorderStroke(1.dp, tint.copy(alpha = if (dark) 0.35f else 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = tint)
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum"
                ),
                color = DashboardTokens.ink(dark),
                maxLines = 1
            )
            Icon(
                Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = tint
            )
        }
    }
}

@Composable
private fun KpiStripCard(
    metrics: List<DriveMetric>,
    columns: Int,
    dark: Boolean
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = DashboardTokens.card(dark),
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column {
            val rows = metrics.chunked(columns)
            rows.forEachIndexed { rowIndex, row ->
                if (rowIndex > 0) {
                    HorizontalDivider(color = colors.outlineVariant)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min)
                ) {
                    row.forEachIndexed { colIndex, metric ->
                        if (colIndex > 0) {
                            VerticalDivider(color = colors.outlineVariant)
                        }
                        KpiTile(
                            metric = metric,
                            dark = dark,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                    repeat(columns - row.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiTile(
    metric: DriveMetric,
    dark: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (metric.highlight) DashboardTokens.accent(dark) else DashboardTokens.ink2(dark)
    Box(
        modifier = modifier
            .clickable(role = Role.Button, onClick = metric.open)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(metric.label),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = DashboardTokens.ink2(dark),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(
                            if (metric.highlight) {
                                DashboardTokens.accent(dark).copy(alpha = if (dark) 0.16f else 0.10f)
                            } else {
                                DashboardTokens.soft(dark)
                            },
                            RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        metric.icon,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = accent
                    )
                }
            }
            Text(
                text = metric.value ?: "—",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.8).sp,
                    fontSize = 28.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (metric.highlight) {
                    Box(
                        Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(DashboardTokens.accent(dark))
                    )
                }
                Text(
                    text = stringResource(metric.baseline),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                    color = if (metric.highlight) DashboardTokens.accent(dark) else colors.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun QuickAccessPanel(
    folders: List<DriveFolder>?,
    quickFolders: List<DriveFolder>,
    dark: Boolean,
    onOpenAllFiles: () -> Unit,
    onOpenFolder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    DashboardPanel(
        title = stringResource(Res.string.desktop_quick_access),
        actionLabel = stringResource(Res.string.home_see_all),
        onAction = onOpenAllFiles,
        dark = dark,
        modifier = modifier
    ) {
        when {
            folders == null -> {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    color = DashboardTokens.accent(dark)
                )
            }

            quickFolders.isEmpty() -> {
                PanelEmptyState(
                    message = Res.string.desktop_no_folders,
                    actionLabel = Res.string.desktop_open_my_drive,
                    onAction = onOpenAllFiles,
                    dark = dark
                )
            }

            else -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    quickFolders.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (folder in row) {
                                FolderShortcutTile(
                                    folder = folder,
                                    dark = dark,
                                    onClick = { onOpenFolder(folder.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderShortcutTile(
    folder: DriveFolder,
    dark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = DashboardTokens.soft(dark),
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(DashboardTokens.card(dark), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                FolderGlyph(
                    folder.icon,
                    Modifier.size(18.dp),
                    defaultTint = DashboardTokens.warn(dark)
                )
            }
            Text(
                text = folder.name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = colors.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RecentFilesPanel(
    state: HomeUiState,
    dark: Boolean,
    onOpenRecent: (() -> Unit)?,
    onOpenFile: (String, PreviewSequence) -> Unit,
    onDownload: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    DashboardPanel(
        title = stringResource(Res.string.settings_recent_files),
        actionLabel = if (onOpenRecent != null) stringResource(Res.string.home_see_all) else null,
        onAction = onOpenRecent,
        dark = dark,
        modifier = modifier
    ) {
        when {
            state.loading || state.rebuilding -> {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    color = DashboardTokens.accent(dark)
                )
            }

            state.recentFiles.isEmpty() -> {
                PanelEmptyState(
                    message = Res.string.desktop_no_recent_files,
                    dark = dark
                )
            }

            else -> {
                Column {
                    state.recentFiles.take(6).forEachIndexed { index, file ->
                        if (index > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        DesktopRecentRow(file, dark, onOpenFile, onDownload)
                    }
                }
            }
        }
    }
}

@Composable
private fun StorageBreakdownPanel(
    totalBytes: Long,
    slices: List<StorageSlice>,
    dark: Boolean,
    onOpenCategory: ((FileCategory) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val total = slices.sumOf { it.totalBytes }.coerceAtLeast(1L)
    DashboardPanel(
        title = stringResource(Res.string.desktop_storage_by_type),
        trailingText = Formatters.bytes(totalBytes),
        dark = dark,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(9.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            for (slice in slices) {
                val weight = (slice.totalBytes.toFloat() / total.toFloat()).coerceAtLeast(0.02f)
                Box(
                    Modifier
                        .weight(weight)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(slice.category.chartColor())
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            slices.forEach { slice ->
                val share = slice.totalBytes.toFloat() / total.toFloat()
                val shareLabel = if (share < 0.001f) {
                    "<0.1%"
                } else {
                    Formatters.percent(share)
                }
                val barColor = slice.category.chartColor()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .then(
                            if (onOpenCategory != null) {
                                Modifier.clickable(role = Role.Button) { onOpenCategory(slice.category) }
                            } else Modifier
                        )
                        .padding(horizontal = 4.dp, vertical = 7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            iconFor(slice.category),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = barColor
                        )
                        Text(
                            text = slice.category.label(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = Formatters.bytes(slice.totalBytes),
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = DashboardTokens.ink2(dark),
                            maxLines = 1
                        )
                        Text(
                            text = shareLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            modifier = Modifier.widthIn(min = 42.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.outlineVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(share.coerceIn(0.01f, 1f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(barColor.copy(alpha = 0.85f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentTransfersPanel(
    transfers: List<TransferTask>,
    dark: Boolean,
    onOpenTransfers: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    DashboardPanel(
        title = stringResource(Res.string.desktop_recent_transfers),
        actionLabel = stringResource(Res.string.home_see_all),
        onAction = onOpenTransfers,
        dark = dark,
        modifier = modifier
    ) {
        Column {
            transfers.forEachIndexed { index, task ->
                if (index > 0) {
                    HorizontalDivider(color = colors.outlineVariant)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button, onClick = onOpenTransfers)
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(DashboardTokens.soft(dark), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (task.type == TransferType.DOWNLOAD || task.type == TransferType.RESTORE) {
                                Icons.Outlined.Download
                            } else {
                                Icons.Outlined.Upload
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = DashboardTokens.accent(dark)
                        )
                    }
                    Text(
                        text = task.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = Formatters.bytes(task.sizeBytes),
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun DesktopRecentFiles(
    onOpenFile: (String, PreviewSequence) -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scroll = rememberLazyListState()
    val messages = remember { SnackbarHostState() }
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    CollectSnackbarMessages(viewModel.messages, messages)
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            Modifier.fillMaxSize(),
            state = scroll,
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item("header") {
                Box(Modifier.fillMaxWidth().widthIn(max = 1180.dp)) {
                    Text(
                        text = stringResource(Res.string.settings_recent_files),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.4).sp
                        )
                    )
                }
            }
            item("content") {
                Surface(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 1180.dp),
                    shape = MaterialTheme.shapes.large,
                    color = DashboardTokens.card(dark),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                        when {
                            state.loading || state.rebuilding -> {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                    color = DashboardTokens.accent(dark)
                                )
                            }

                            state.recentFiles.isEmpty() -> {
                                PanelEmptyState(Res.string.desktop_no_recent_files, dark = dark)
                            }

                            else -> {
                                state.recentFiles.forEachIndexed { index, file ->
                                    if (index > 0) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    }
                                    DesktopRecentRow(file, dark, onOpenFile, viewModel::download)
                                }
                            }
                        }
                    }
                }
            }
        }
        VerticalScrollbar(scroll, PaddingValues(vertical = 8.dp))
        Box(Modifier.align(Alignment.BottomCenter)) { BottomBarSnackbarHost(messages) }
    }
}

@Composable
private fun DesktopRecentRow(
    file: DriveFile,
    dark: Boolean,
    onOpenFile: (String, PreviewSequence) -> Unit,
    onDownload: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(MaterialTheme.shapes.small)
                .clickable(role = Role.Button) {
                    onOpenFile(
                        file.id,
                        PreviewSequence(
                            sortField = FileSortField.DATE_ADDED,
                            sortDirection = SortDirection.DESCENDING
                        )
                    )
                }
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(DashboardTokens.soft(dark), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    iconFor(file.category),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = DashboardTokens.accent(dark)
                )
            }
            Text(
                text = file.name,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = Formatters.bytes(file.sizeBytes),
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = colors.onSurfaceVariant,
                maxLines = 1
            )
        }
        Spacer(Modifier.width(4.dp))
        IconButton(
            onClick = { onDownload(file.id) },
            enabled = file.hasRemoteCopy,
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                Icons.Outlined.Download,
                contentDescription = stringResource(Res.string.desktop_download_file, file.name),
                modifier = Modifier.size(18.dp),
                tint = if (file.hasRemoteCopy) DashboardTokens.ink2(dark) else colors.outlineVariant
            )
        }
    }
}

private data class DriveMetric(
    val label: StringResource,
    val value: String?,
    val baseline: StringResource,
    val icon: ImageVector,
    val highlight: Boolean,
    val open: () -> Unit
)

@Composable
private fun DashboardPanel(
    title: String,
    dark: Boolean,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    trailingText: String? = null,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = DashboardTokens.card(dark),
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                when {
                    actionLabel != null && onAction != null -> {
                        TextButton(
                            onClick = onAction,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text(
                                text = actionLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium)
                            )
                        }
                    }

                    trailingText != null -> {
                        Text(
                            text = trailingText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun PanelEmptyState(
    message: StringResource,
    dark: Boolean,
    actionLabel: StringResource? = null,
    onAction: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = DashboardTokens.soft(dark)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(message),
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
            if (actionLabel != null && onAction != null) {
                TextButton(
                    onClick = onAction,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        stringResource(actionLabel),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium)
                    )
                }
            }
        }
    }
}
