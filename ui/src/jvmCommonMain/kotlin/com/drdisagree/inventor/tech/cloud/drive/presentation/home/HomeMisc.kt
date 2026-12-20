package com.drdisagree.inventor.tech.cloud.drive.presentation.home

import com.drdisagree.inventor.tech.cloud.drive.core.network.NetworkStatus
import com.drdisagree.inventor.tech.cloud.drive.core.permissions.AppPermission
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramConnectionState
import com.drdisagree.inventor.tech.cloud.drive.domain.model.BackupHold
import com.drdisagree.inventor.tech.cloud.drive.domain.model.BackupSession
import com.drdisagree.inventor.tech.cloud.drive.domain.model.DriveChannel

internal data class HomeMisc(
    val syncing: Boolean,
    val session: BackupSession?,
    val connection: TelegramConnectionState,
    val network: NetworkStatus,
    val missing: List<AppPermission>,
    val activeDrive: DriveChannel?,
    val autoBackupEnabled: Boolean,
    val appLockEnabled: Boolean,
    val showArchivedSection: Boolean,
    val showHiddenSection: Boolean,
    val showRecentSection: Boolean,
    val backupHold: BackupHold?
)
