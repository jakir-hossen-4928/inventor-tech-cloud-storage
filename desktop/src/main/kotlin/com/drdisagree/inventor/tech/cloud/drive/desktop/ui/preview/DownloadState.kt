package com.drdisagree.inventor.tech.cloud.drive.desktop.ui.preview

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.runtime.Composable
import com.drdisagree.inventor.tech.cloud.drive.presentation.common.Formatters
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.EmptyState
import com.drdisagree.inventor.tech.cloud.drive.resources.Res
import com.drdisagree.inventor.tech.cloud.drive.resources.common_download
import com.drdisagree.inventor.tech.cloud.drive.resources.preview_download_view
import com.drdisagree.inventor.tech.cloud.drive.resources.preview_requires_download
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DownloadState(sizeBytes: Long, onDownload: () -> Unit) {
    EmptyState(
        icon = Icons.Filled.Download,
        title = stringResource(Res.string.preview_download_view),
        description = stringResource(
            Res.string.preview_requires_download,
            Formatters.bytes(sizeBytes)
        ),
        actionLabel = stringResource(Res.string.common_download),
        onAction = onDownload
    )
}
