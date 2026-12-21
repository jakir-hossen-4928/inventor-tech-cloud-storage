package com.drdisagree.inventor.tech.cloud.drive.data.repository

import com.drdisagree.inventor.tech.cloud.drive.core.files.MergedFolders
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.StreamCrypto
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.WrappedKeyRepository
import com.drdisagree.inventor.tech.cloud.drive.core.files.NoteStore
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.InventorTechCloudDriveDatabase
import com.drdisagree.inventor.tech.cloud.drive.data.remote.telegram.ManifestCodec
import com.drdisagree.inventor.tech.cloud.drive.data.remote.telegram.RemoteFileManifest
import com.drdisagree.inventor.tech.cloud.drive.domain.model.UserPreferences
import com.drdisagree.inventor.tech.cloud.drive.testing.testDriveKeys
import com.drdisagree.inventor.tech.cloud.drive.testing.unused
import java.io.File
import kotlinx.coroutines.Dispatchers

internal class SyncHarness(val telegram: FakeTelegram = FakeTelegram()) : AutoCloseable {
    private val dbFile = File.createTempFile("inventor-tech-cloud-drive-sync", ".db")
    val database: InventorTechCloudDriveDatabase = Room.databaseBuilder<InventorTechCloudDriveDatabase>(name = dbFile.absolutePath)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

    val settings = FakeSettings(UserPreferences(storageChatId = TEST_CHAT))
    val scheduler = CountingScheduler()
    val driveKeys = testDriveKeys(
        object : WrappedKeyRepository by unused() {
            override fun exists(name: String): Boolean = false
            override fun get(name: String): ByteArray? = null
        },
        settings,
        database.storageChannelDao()
    )
    val codec = ManifestCodec(StreamCrypto(), driveKeys)
    val activeChannel = ActiveChannel(settings)
    val folderPaths = FolderPathResolver(
        database.folderDao(),
        activeChannel,
        database.folderTombstoneDao()
    )
    val storagePaths = FakeStoragePaths()
    val folderMerger = FolderMerger(
        database.folderDao(),
        database.fileDao(),
        database.folderTombstoneDao(),
        database,
        MergedFolders()
    )
    val folderState = FolderStateSynchronizer(
        storagePaths,
        telegram,
        database.folderDao(),
        database.folderTombstoneDao(),
        settings,
        StreamCrypto(),
        driveKeys,
        folderMerger
    )
    val indexSnapshot = IndexSnapshot(storagePaths, telegram, folderState)
    val noteStore = NoteStore(storagePaths)

    fun newSync() = SyncRepositoryImpl(
        telegramClient = telegram,
        fileDao = database.fileDao(),
        manifestCodec = codec,
        driveKeys = driveKeys,
        pendingDeleteDao = database.pendingDeleteDao(),
        filePartDao = database.filePartDao(),
        folderDao = database.folderDao(),
        folderPathResolver = folderPaths,
        activeChannel = activeChannel,
        channelOwnership = ChannelOwnership(
            database.fileDao(),
            database.folderDao(),
            database.exclusionDao()
        ),
        folderStateSynchronizer = folderState,
        folderMerger = folderMerger,
        indexSnapshot = indexSnapshot,
        publishScheduler = scheduler,
        settingsRepository = settings,
        noteStore = noteStore,
        transferDao = database.transferDao(),
        database = database
    )

    fun caption(manifest: RemoteFileManifest) = codec.encode(manifest, encrypt = false, chatId = TEST_CHAT)

    override fun close() {
        database.close()
        dbFile.delete()
        telegram.cleanUp()
        storagePaths.cacheDir.deleteRecursively()
        storagePaths.filesDir.deleteRecursively()
    }
}
