package com.drdisagree.inventor.tech.cloud.drive.presentation.platform

import androidx.compose.runtime.staticCompositionLocalOf

interface ImageClipboard {

    val confirmsCopy: Boolean

    suspend fun copy(path: String, mimeType: String): Boolean
}

val LocalImageClipboard = staticCompositionLocalOf<ImageClipboard> {
    error("ImageClipboard is not provided")
}
