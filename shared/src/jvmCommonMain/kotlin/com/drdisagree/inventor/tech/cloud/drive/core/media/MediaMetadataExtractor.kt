package com.drdisagree.inventor.tech.cloud.drive.core.media

import java.io.File

interface MediaMetadataExtractor {

    fun extract(file: File, mimeType: String): MediaInfo
}
