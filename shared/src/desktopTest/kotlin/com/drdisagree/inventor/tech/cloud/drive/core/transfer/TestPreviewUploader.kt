package com.drdisagree.inventor.tech.cloud.drive.core.transfer

import com.drdisagree.inventor.tech.cloud.drive.core.crypto.StreamCrypto
import com.drdisagree.inventor.tech.cloud.drive.core.media.ThumbnailMemoryCache
import com.drdisagree.inventor.tech.cloud.drive.core.media.ThumbnailStore
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramClient
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.InventorTechCloudDriveDatabase
import com.drdisagree.inventor.tech.cloud.drive.data.remote.telegram.ManifestCodec
import com.drdisagree.inventor.tech.cloud.drive.data.repository.ActiveChannel
import com.drdisagree.inventor.tech.cloud.drive.data.repository.FileManifestPublisher
import com.drdisagree.inventor.tech.cloud.drive.data.repository.FolderPathResolver
import com.drdisagree.inventor.tech.cloud.drive.testing.testDriveKeys
import com.drdisagree.inventor.tech.cloud.drive.testing.unused

internal fun testPreviewUploader(
    database: InventorTechCloudDriveDatabase,
    telegram: TelegramClient = unused(),
    thumbnails: ThumbnailStore = unused()
): PreviewUploader = PreviewUploader(
    telegramClient = telegram,
    driveKeys = testDriveKeys(),
    streamCrypto = StreamCrypto(),
    thumbnailStore = thumbnails,
    storagePaths = unused(),
    fileDao = database.fileDao(),
    thumbnailDao = database.thumbnailDao(),
    thumbnailMemoryCache = object : ThumbnailMemoryCache {
        override fun remove(fileId: String) = Unit
        override fun clear() = Unit
    },
    manifestPublisher = FileManifestPublisher(
        telegram,
        ManifestCodec(StreamCrypto(), testDriveKeys()),
        FolderPathResolver(
            database.folderDao(),
            ActiveChannel(unused()),
            database.folderTombstoneDao()
        ),
        database.filePartDao()
    )
)
