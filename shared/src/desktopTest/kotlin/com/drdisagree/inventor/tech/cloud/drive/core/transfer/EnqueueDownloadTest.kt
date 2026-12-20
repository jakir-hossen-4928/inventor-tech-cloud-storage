package com.drdisagree.inventor.tech.cloud.drive.core.transfer

import com.drdisagree.inventor.tech.cloud.drive.core.common.AppResult
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.SecureFileDeleter
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.StreamCrypto
import com.drdisagree.inventor.tech.cloud.drive.core.files.AppStoragePaths
import com.drdisagree.inventor.tech.cloud.drive.core.files.StorageInspector
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.FileEntity
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.TransferEntity
import com.drdisagree.inventor.tech.cloud.drive.data.remote.telegram.ManifestCodec
import com.drdisagree.inventor.tech.cloud.drive.data.repository.SyncHarness
import com.drdisagree.inventor.tech.cloud.drive.data.repository.TransferRepositoryImpl
import com.drdisagree.inventor.tech.cloud.drive.domain.model.BackupState
import com.drdisagree.inventor.tech.cloud.drive.domain.model.FileCategory
import com.drdisagree.inventor.tech.cloud.drive.domain.model.TransferState
import com.drdisagree.inventor.tech.cloud.drive.domain.model.TransferType
import com.drdisagree.inventor.tech.cloud.drive.domain.usecase.ValidateUploadUseCase
import com.drdisagree.inventor.tech.cloud.drive.testing.testDriveKeys
import com.drdisagree.inventor.tech.cloud.drive.testing.unused
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EnqueueDownloadTest {

    @Test
    fun `re-enqueuing a paused download resumes it, raises priority, and kicks the scheduler`() =
        runBlocking {
            val root = Files.createTempDirectory("enqueue-download-test").toFile()
            try {
                SyncHarness().use { harness ->
                    val fileDao = harness.database.fileDao()
                    val transferDao = harness.database.transferDao()
                    var kicks = 0
                    val repo = repository(harness, root) { kicks++ }

                    fileDao.upsert(remoteFile("file-1", "report.pdf", sizeBytes = 1024))
                    transferDao.upsert(
                        TransferEntity(
                            id = "paused-tx",
                            type = TransferType.DOWNLOAD,
                            fileId = "file-1",
                            displayName = "report.pdf",
                            localPath = null,
                            chatId = 1L,
                            messageId = null,
                            remoteFileId = "remote-1",
                            sizeBytes = 1024,
                            state = TransferState.PAUSED,
                            priority = 0,
                            errorMessage = "Paused",
                            createdAt = 1L,
                            updatedAt = 1L
                        )
                    )

                    val result = repo.enqueueDownload("file-1")

                    assertTrue(result is AppResult.Success)
                    assertEquals("paused-tx", (result as AppResult.Success).value)
                    val updated = transferDao.byId("paused-tx")!!
                    assertEquals(TransferState.QUEUED, updated.state)
                    assertNull(updated.errorMessage)
                    assertTrue(updated.priority > 0)
                    assertEquals(1, kicks)
                }
            } finally {
                root.deleteRecursively()
            }
        }

    @Test
    fun `re-enqueuing a queued download kicks the scheduler and prioritizes it over backups`() =
        runBlocking {
            val root = Files.createTempDirectory("enqueue-download-test").toFile()
            try {
                SyncHarness().use { harness ->
                    val fileDao = harness.database.fileDao()
                    val transferDao = harness.database.transferDao()
                    var kicks = 0
                    val repo = repository(harness, root) { kicks++ }

                    fileDao.upsert(remoteFile("file-2", "invoice.pdf", sizeBytes = 2048))
                    transferDao.upsert(
                        TransferEntity(
                            id = "queued-tx",
                            type = TransferType.DOWNLOAD,
                            fileId = "file-2",
                            displayName = "invoice.pdf",
                            localPath = null,
                            chatId = 1L,
                            messageId = null,
                            remoteFileId = "remote-2",
                            sizeBytes = 2048,
                            state = TransferState.QUEUED,
                            priority = 0,
                            createdAt = 1L,
                            updatedAt = 1L
                        )
                    )

                    val result = repo.enqueueDownload("file-2")

                    assertTrue(result is AppResult.Success)
                    val updated = transferDao.byId("queued-tx")!!
                    assertEquals(TransferState.QUEUED, updated.state)
                    assertTrue(updated.priority > 0)
                    assertEquals(1, kicks)
                }
            } finally {
                root.deleteRecursively()
            }
        }

    private fun repository(
        harness: SyncHarness,
        root: File,
        onKick: () -> Unit
    ) = TransferRepositoryImpl(
        transferDao = harness.database.transferDao(),
        fileDao = harness.database.fileDao(),
        telegramClient = unused(),
        transferScheduler = object : TransferScheduler {
            override fun kick(allowMetered: Boolean) = onKick()
            override fun rekick(allowMetered: Boolean) = onKick()
        },
        settingsRepository = harness.settings,
        validateUpload = ValidateUploadUseCase(),
        storageInspector = StorageInspector(
            object : AppStoragePaths by unused() {
                override val filesDir: File = root
            }
        ),
        backupSessionTracker = NoOpBackupSessionTracker(),
        driveKeys = harness.driveKeys,
        missingSourceCleaner = MissingSourceCleaner(
            fileDao = harness.database.fileDao(),
            transferDao = harness.database.transferDao(),
            backupDao = harness.database.backupDao(),
            partUploader = PartUploader(
                storagePaths = unused(),
                telegramClient = unused(),
                filePartDao = harness.database.filePartDao(),
                manifestCodec = ManifestCodec(StreamCrypto(), testDriveKeys()),
                streamCrypto = StreamCrypto(),
                driveKeys = testDriveKeys(),
                thumbnailStore = unused(),
                dispatchers = unused(),
                pendingDeleteDao = harness.database.pendingDeleteDao(),
                publishScheduler = unused()
            ),
            thumbnailDao = harness.database.thumbnailDao(),
            secureFileDeleter = SecureFileDeleter(),
            backupSessionTracker = NoOpBackupSessionTracker()
        )
    )

    private fun remoteFile(id: String, name: String, sizeBytes: Long) = FileEntity(
        id = id,
        folderId = null,
        name = name,
        sizeBytes = sizeBytes,
        mimeType = "application/pdf",
        category = FileCategory.DOCUMENT,
        localPath = null,
        contentHash = null,
        chatId = 1L,
        messageId = 10L,
        remoteFileId = "remote-$id",
        remoteUniqueId = "unique-$id",
        backupState = BackupState.NONE,
        createdAt = 1L,
        modifiedAt = 1L,
        addedAt = 1L
    )
}
