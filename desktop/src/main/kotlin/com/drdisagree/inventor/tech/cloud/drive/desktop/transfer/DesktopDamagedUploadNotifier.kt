package com.drdisagree.inventor.tech.cloud.drive.desktop.transfer

import com.drdisagree.inventor.tech.cloud.drive.core.transfer.DamagedUploadNotifier
import com.drdisagree.inventor.tech.cloud.drive.core.transfer.DamagedUploads

class DesktopDamagedUploadNotifier(
    private val damagedUploads: DamagedUploads
) : DamagedUploadNotifier {

    override fun report(fileName: String) = damagedUploads.add(fileName)
}
