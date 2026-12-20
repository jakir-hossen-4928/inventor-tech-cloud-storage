package com.drdisagree.inventor.tech.cloud.drive.core.media

interface ThumbnailMemoryCache {

    fun remove(fileId: String)

    fun clear()
}
