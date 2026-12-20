package com.drdisagree.inventor.tech.cloud.drive.data.repository

import com.drdisagree.inventor.tech.cloud.drive.core.common.AppResult
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.StreamCrypto
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.inImmediateTransaction
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.FileEntity
import com.drdisagree.inventor.tech.cloud.drive.domain.model.BackupState
import com.drdisagree.inventor.tech.cloud.drive.domain.model.FileCategory
import com.drdisagree.inventor.tech.cloud.drive.testing.testDriveKeys
import com.drdisagree.inventor.tech.cloud.drive.testing.unused
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LargeIdListTest {

    private val harness = SyncHarness()
    private val database = harness.database
    private val ids = List(COUNT) { "f$it" }

    @After
    fun tearDown() = harness.close()

    @Test
    fun `sync drops more files deleted elsewhere than one statement can bind`() = runBlocking {
        insertAll()
        harness.telegram.documents = listOf(document(1_000_000, harness.caption(manifest("kept", "a.jpg"))))

        harness.newSync().fullResync()

        assertEquals(1, database.fileDao().fileCount(TEST_CHAT))
    }

    @Test
    fun `bulk actions on a selection larger than one statement can bind`() = runBlocking {
        insertAll()
        val repository = repository()

        repository.setFilesFavorite(ids, true)

        assertEquals(COUNT, repository.getFiles(ids).count { it.isFavorite })
        assertEquals(COUNT, repository.observeFilesByIds(ids).first().size)
        assertTrue(repository.moveFiles(ids, null) is AppResult.Success)
    }

    private suspend fun insertAll() {
        database.inImmediateTransaction {
            ids.forEachIndexed { index, id -> database.fileDao().upsert(row(id, index + 1L)) }
        }
    }

    private fun row(id: String, messageId: Long) = FileEntity(
        id = id,
        folderId = null,
        name = "$id.jpg",
        sizeBytes = 10,
        mimeType = "image/jpeg",
        category = FileCategory.IMAGE,
        localPath = null,
        contentHash = null,
        chatId = TEST_CHAT,
        messageId = messageId,
        remoteFileId = "remote-$id",
        remoteUniqueId = "unique-$id",
        backupState = BackupState.BACKED_UP,
        createdAt = 1,
        modifiedAt = 1,
        addedAt = 1
    )

    private fun repository() = FileRepositoryImpl(
        fileDao = database.fileDao(),
        folderDao = database.folderDao(),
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

    private companion object {
        const val COUNT = 33_000
    }
}
