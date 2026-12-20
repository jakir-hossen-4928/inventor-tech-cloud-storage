package com.drdisagree.inventor.tech.cloud.drive.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import com.drdisagree.inventor.tech.cloud.drive.resources.Res
import com.drdisagree.inventor.tech.cloud.drive.resources.common_backup_failed
import com.drdisagree.inventor.tech.cloud.drive.resources.common_backup_not_backed_up
import com.drdisagree.inventor.tech.cloud.drive.resources.common_backup_queued
import com.drdisagree.inventor.tech.cloud.drive.resources.common_backup_uploading
import com.drdisagree.inventor.tech.cloud.drive.domain.model.BackupState
import com.drdisagree.inventor.tech.cloud.drive.domain.model.DriveFile
import com.drdisagree.inventor.tech.cloud.drive.presentation.theme.EnterpriseTheme

/** A file already in Telegram draws nothing: a badge on every row would carry no information. */
@Composable
fun BackupStateBadge(file: DriveFile, modifier: Modifier = Modifier) {
    if (file.backupState == BackupState.BACKED_UP) return
    val tokens = EnterpriseTheme.colors

    val (icon, tint, label) = when (file.backupState) {
        BackupState.UPLOADING -> Triple(
            Icons.Filled.CloudUpload,
            tokens.accent,
            stringResource(Res.string.common_backup_uploading)
        )

        BackupState.QUEUED -> Triple(
            Icons.Filled.CloudQueue,
            tokens.warning,
            stringResource(Res.string.common_backup_queued)
        )

        BackupState.FAILED -> Triple(
            Icons.Filled.ErrorOutline,
            tokens.error,
            stringResource(Res.string.common_backup_failed)
        )

        else -> Triple(
            Icons.Filled.CloudOff,
            tokens.textMuted,
            stringResource(Res.string.common_backup_not_backed_up)
        )
    }
    Icon(
        imageVector = icon,
        contentDescription = label,
        modifier = modifier.size(18.dp),
        tint = tint
    )
}
