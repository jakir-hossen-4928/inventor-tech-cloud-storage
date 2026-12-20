package com.drdisagree.inventor.tech.cloud.drive.core.transfer

fun interface DamagedUploadNotifier {
    fun report(fileName: String)
}
