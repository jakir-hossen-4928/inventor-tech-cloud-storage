package com.drdisagree.inventor.tech.cloud.drive.desktop.media

import com.drdisagree.inventor.tech.cloud.drive.core.media.ThumbnailMemoryCache

class NoopThumbnailMemoryCache : ThumbnailMemoryCache {

    override fun remove(fileId: String) {
    }

    override fun clear() {
    }
}
