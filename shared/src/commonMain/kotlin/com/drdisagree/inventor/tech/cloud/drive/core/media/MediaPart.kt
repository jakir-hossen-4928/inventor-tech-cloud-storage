package com.drdisagree.inventor.tech.cloud.drive.core.media

data class MediaPart(
    val remoteFileId: String,
    val plainOffset: Long,
    val plainSize: Long
)
