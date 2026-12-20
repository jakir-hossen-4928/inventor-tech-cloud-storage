package com.drdisagree.inventor.tech.cloud.drive.core.media

import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramFileInfo
import java.io.File

internal val TelegramFileInfo.hasLocalCopy: Boolean
    get() = isDownloadingCompleted && localPath?.let { File(it).isFile } == true
