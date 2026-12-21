package com.drdisagree.inventor.tech.cloud.drive.data.repository

import com.drdisagree.inventor.tech.cloud.drive.core.common.AppResult
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.SecureFileDeleter
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.StreamCrypto
import com.drdisagree.inventor.tech.cloud.drive.core.publish.PublishOutboxDrainer
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.TransferRepository
import com.drdisagree.inventor.tech.cloud.drive.testing.testDriveKeys
import com.drdisagree.inventor.tech.cloud.drive.testing.unused
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Two installs of the app pointed at the same Telegram storage, the way two devices share a drive:
 * folder changes made on one have to arrive on the other, and a device that connects later has to
 * pick up the existing tree.
 */
class TwoDeviceFolderSyncTest {

    private val cloud = FakeTelegram()
    private val deviceA = SyncHarness(cloud)
    private val deviceB = SyncHarness(cloud)

    @After
    fun tearDown() {
        deviceA.close()
        deviceB.close()
    }

    @Test
    fun `a folder tree created on one device reaches a newly connected device`() = runBlocking {
        val repoA = files(deviceA)
        val trips = repoA.createFolder(null, "Trips").success().id
        val camera = repoA.createFolder(trips, "Camera").success().id

        assertTrue(publishOutbox(deviceA))
        assertEquals(0, deviceA.database.folderDao().pendingPublishCount())
        assertTrue(deviceB.database.folderDao().allFolders(TEST_CHAT).isEmpty())

        deviceB.newSync().fullResync()

        val onB = deviceB.database.folderDao()
        assertEquals("Trips", onB.byId(trips)!!.name)
        assertEquals("Camera", onB.byId(camera)!!.name)
        assertEquals(trips, onB.byId(camera)!!.parentId)
    }

    @Test
    fun `rename move trash and delete on one device reach the other`() = runBlocking {
        val repoA = files(deviceA)
        val trips = repoA.createFolder(null, "Trips").success().id
        val camera = repoA.createFolder(trips, "Camera").success().id
        val archive = repoA.createFolder(null, "Archive").success().id
        assertTrue(publishOutbox(deviceA))
        deviceB.newSync().fullResync()

        delay(10)
        assertTrue(repoA.renameFolder(trips, "Journeys") is AppResult.Success)
        assertTrue(publishOutbox(deviceA))
        deviceB.newSync().fullResync()
        assertEquals("Journeys", deviceB.database.folderDao().byId(trips)!!.name)

        delay(10)
        assertTrue(repoA.moveFolder(camera, archive) is AppResult.Success)
        assertTrue(publishOutbox(deviceA))
        deviceB.newSync().fullResync()
        assertEquals(archive, deviceB.database.folderDao().byId(camera)!!.parentId)

        delay(10)
        val trashA = trash(deviceA)
        assertTrue(trashA.moveFolderToTrash(camera) is AppResult.Success)
        assertTrue(publishOutbox(deviceA))
        deviceB.newSync().fullResync()
        val trashedOnB = deviceB.database.folderDao().byId(camera)!!
        assertNotNull(trashedOnB.trashedAt)
        assertNull(trashedOnB.parentId)
        assertEquals(archive, trashedOnB.preTrashParentId)

        delay(10)
        assertTrue(trashA.deleteFolderPermanently(camera) is AppResult.Success)
        assertTrue(publishOutbox(deviceA))
        deviceB.newSync().fullResync()
        assertNull(deviceB.database.folderDao().byId(camera))
        assertNotNull(deviceB.database.folderTombstoneDao().idIfDeleted(camera))
    }

    @Test
    fun `a folder created while offline is published once the connection returns`() = runBlocking {
        cloud.failUploads = true
        val repoA = files(deviceA)
        val trips = repoA.createFolder(null, "Trips").success().id

        assertFalse(publishOutbox(deviceA))
        assertTrue(deviceA.database.folderDao().pendingPublishCount() > 0)
        deviceB.newSync().fullResync()
        assertNull(deviceB.database.folderDao().byId(trips))

        cloud.failUploads = false
        assertTrue(publishOutbox(deviceA))
        assertEquals(0, deviceA.database.folderDao().pendingPublishCount())
        deviceB.newSync().fullResync()
        assertEquals("Trips", deviceB.database.folderDao().byId(trips)!!.name)
    }

    private suspend fun <T> AppResult<T>.success(): T =
        (this as AppResult.Success).value

    private suspend fun publishOutbox(harness: SyncHarness): Boolean =
        PublishOutboxDrainer(
            fileDao = harness.database.fileDao(),
            folderDao = harness.database.folderDao(),
            pendingDeleteDao = harness.database.pendingDeleteDao(),
            telegramClient = harness.telegram,
            manifestPublisher = FileManifestPublisher(
                harness.telegram,
                harness.codec,
                harness.folderPaths,
                harness.database.filePartDao()
            ),
            folderStateSynchronizer = harness.folderState,
            tombstoneDao = harness.database.folderTombstoneDao(),
            database = harness.database
        ).drain(isStopped = { false })

    private fun files(harness: SyncHarness) = FileRepositoryImpl(
        fileDao = harness.database.fileDao(),
        folderDao = harness.database.folderDao(),
        publishScheduler = harness.scheduler,
        localCopyDeleter = unused(),
        telegramClient = harness.telegram,
        manifestCodec = harness.codec,
        folderPathResolver = harness.folderPaths,
        activeChannel = harness.activeChannel,
        noteStore = harness.noteStore,
        streamCrypto = StreamCrypto(),
        driveKeys = testDriveKeys(),
        settingsRepository = harness.settings,
        fileImporter = unused(),
        mediaMetadataExtractor = unused()
    )

    private fun trash(harness: SyncHarness) = TrashRepositoryImpl(
        storagePaths = harness.storagePaths,
        fileDao = harness.database.fileDao(),
        folderDao = harness.database.folderDao(),
        backupDao = harness.database.backupDao(),
        thumbnailDao = harness.database.thumbnailDao(),
        telegramClient = harness.telegram,
        secureFileDeleter = SecureFileDeleter(),
        publishScheduler = harness.scheduler,
        pendingDeleteDao = harness.database.pendingDeleteDao(),
        filePartDao = harness.database.filePartDao(),
        activeChannel = harness.activeChannel,
        transferRepository = unused<TransferRepository>(),
        tombstoneDao = harness.database.folderTombstoneDao()
    )
}
