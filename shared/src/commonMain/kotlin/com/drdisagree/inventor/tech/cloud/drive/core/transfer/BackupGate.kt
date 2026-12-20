package com.drdisagree.inventor.tech.cloud.drive.core.transfer

import com.drdisagree.inventor.tech.cloud.drive.core.network.NetworkStatus
import com.drdisagree.inventor.tech.cloud.drive.domain.model.BackupHold
import com.drdisagree.inventor.tech.cloud.drive.domain.model.UserPreferences

/** Applies to backup transfers only; uploads and downloads the user starts are never held. */
object BackupGate {

    fun hold(prefs: UserPreferences, network: NetworkStatus, charging: Boolean): BackupHold? = when {
        prefs.backupChargingOnly && !charging -> BackupHold.CHARGER
        prefs.backupWifiOnly && network != NetworkStatus.UNMETERED -> BackupHold.WIFI
        else -> null
    }
}
