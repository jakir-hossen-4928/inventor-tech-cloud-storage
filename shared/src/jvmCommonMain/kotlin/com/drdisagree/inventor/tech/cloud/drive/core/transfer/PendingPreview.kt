package com.drdisagree.inventor.tech.cloud.drive.core.transfer

import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.FileEntity

data class PendingPreview(
    val entity: FileEntity,
    val chatId: Long,
    val encrypt: Boolean,
    val thumbnailPath: String?,
    val previousIcon: String?,
    val contentChanged: Boolean,
    val supersededMessageId: Long?
)
