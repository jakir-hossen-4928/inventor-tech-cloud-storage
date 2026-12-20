package com.drdisagree.inventor.tech.cloud.drive.desktop.transfer

import com.drdisagree.inventor.tech.cloud.drive.core.transfer.BackupResumeScheduler

class DesktopBackupResumeScheduler : BackupResumeScheduler {
    override fun resumeWhen(chargingOnly: Boolean, wifiOnly: Boolean) = Unit
}
