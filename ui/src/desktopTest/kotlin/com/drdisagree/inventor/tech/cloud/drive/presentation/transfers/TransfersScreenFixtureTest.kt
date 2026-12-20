package com.drdisagree.inventor.tech.cloud.drive.presentation.transfers

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.drdisagree.inventor.tech.cloud.drive.core.files.DownloadWriter
import com.drdisagree.inventor.tech.cloud.drive.data.repository.ActiveChannel
import com.drdisagree.inventor.tech.cloud.drive.domain.model.TransferProgress
import com.drdisagree.inventor.tech.cloud.drive.domain.model.TransferSection
import com.drdisagree.inventor.tech.cloud.drive.domain.model.TransferState
import com.drdisagree.inventor.tech.cloud.drive.domain.model.TransferTask
import com.drdisagree.inventor.tech.cloud.drive.domain.model.TransferType
import com.drdisagree.inventor.tech.cloud.drive.domain.model.UserPreferences
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.SettingsRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.TransferRepository
import com.drdisagree.inventor.tech.cloud.drive.presentation.common.Formatters
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.LocalPlatformCapabilities
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.PlatformCapabilities
import com.drdisagree.inventor.tech.cloud.drive.presentation.theme.InventorTechCloudDriveTheme
import com.drdisagree.inventor.tech.cloud.drive.resources.Res
import com.drdisagree.inventor.tech.cloud.drive.resources.transfer_state_completed
import com.drdisagree.inventor.tech.cloud.drive.resources.transfer_state_paused
import com.drdisagree.inventor.tech.cloud.drive.resources.transfer_state_queued
import com.drdisagree.inventor.tech.cloud.drive.resources.transfers_failed_downloads
import com.drdisagree.inventor.tech.cloud.drive.testing.unused
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.jetbrains.compose.resources.getString
import org.junit.AfterClass
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import java.io.File
import javax.imageio.ImageIO

/**
 * The download view the user asked for: percent, explicit state words, the failure reason and
 * the save location, rendered from the real screen without a Telegram account.
 */
class TransfersScreenFixtureTest {
    companion object {
        @JvmStatic
        @BeforeClass
        fun setupDispatcher() = Dispatchers.setMain(Dispatchers.Unconfined)

        @JvmStatic
        @AfterClass
        fun resetDispatcher() = Dispatchers.resetMain()
    }

    @get:Rule
    val rule = createComposeRule()

    private val dark = mutableStateOf(false)
    private val downloadRoot = "C:\\Users\\Tester\\Downloads\\InventorTechCloudDrive"

    private val active = listOf(
        task(
            id = "run1", type = TransferType.DOWNLOAD, name = "quarterly-report.pdf",
            size = 100_000_000, done = 42_000_000, state = TransferState.RUNNING, speed = 5_000_000
        ),
        task(
            id = "queue1", type = TransferType.DOWNLOAD, name = "backup-archive.zip",
            size = 50_000_000, done = 0, state = TransferState.QUEUED
        )
    )
    private val paused = listOf(
        task(
            id = "pause1", type = TransferType.UPLOAD, name = "video.mov",
            size = 80_000_000, done = 20_000_000, state = TransferState.PAUSED
        )
    )
    private val failed = listOf(
        task(
            id = "fail1", type = TransferType.DOWNLOAD, name = "invoices.pdf",
            size = 10_000_000, done = 4_000_000, state = TransferState.FAILED,
            error = "Network dropped"
        )
    )
    private val completed = listOf(
        task(
            id = "done1", type = TransferType.DOWNLOAD, name = "photo.jpg",
            size = 5_000_000, done = 5_000_000, state = TransferState.COMPLETED
        )
    )

    private val repository = object : TransferRepository by unused() {
        override fun observeSection(
            section: TransferSection,
            limit: Int,
            chatId: Long?
        ): Flow<List<TransferTask>> = flowOf(
            when (section) {
                TransferSection.ACTIVE -> active
                TransferSection.PAUSED -> paused
                TransferSection.FAILED -> failed
                TransferSection.COMPLETED -> completed
            }
        )

        override fun observeSectionCount(section: TransferSection, chatId: Long?): Flow<Int> =
            flowOf(
                when (section) {
                    TransferSection.ACTIVE -> active.size
                    TransferSection.PAUSED -> paused.size
                    TransferSection.FAILED -> failed.size
                    TransferSection.COMPLETED -> completed.size
                }
            )

        override fun observeActiveProgress(chatId: Long?): Flow<TransferProgress> =
            flowOf(TransferProgress(count = 2, totalBytes = 300_000_000, doneBytes = 120_000_000))
    }

    private val settings = object : SettingsRepository by unused() {
        override val preferences = flowOf(UserPreferences())
    }

    private val writer = object : DownloadWriter by unused() {
        override fun rootPath(): String = downloadRoot
    }

    @Test
    fun downloadViewShowsPercentStatesErrorsAndSaveLocation() {
        val viewModel = TransfersViewModel(repository, ActiveChannel(settings), writer)
        rule.setContent {
            CompositionLocalProvider(LocalPlatformCapabilities provides desktopCapabilities) {
                InventorTechCloudDriveTheme(darkTheme = dark.value) {
                    Surface(
                        Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        TransfersScreen(onBack = {}, viewModel = viewModel)
                    }
                }
            }
        }

        // Real-time percent on the running download.
        assertShown(Formatters.percent(0.42f))
        // Aggregate progress bar above the list.
        assertShown(Formatters.bytes(120_000_000))
        // Explicit state words so a row without a bar still reads as waiting or done.
        assertShown(runBlocking { getString(Res.string.transfer_state_queued) })
        assertShown(runBlocking { getString(Res.string.transfer_state_paused) })
        assertShown(runBlocking { getString(Res.string.transfer_state_completed) })
        // Failure reason and the failed-downloads section.
        assertShown("Network dropped")
        assertShown(runBlocking { getString(Res.string.transfers_failed_downloads) })
        // Where downloads land.
        assertShown(downloadRoot)

        saveScreenshot("transfers-light-fixture")
        rule.runOnIdle { dark.value = true }
        rule.waitForIdle()
        saveScreenshot("transfers-dark-fixture")
    }

    private fun assertShown(text: String) {
        rule.waitUntil(5_000) {
            rule.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun saveScreenshot(name: String) {
        val output = System.getenv("INVENTOR_TECH_QA_SCREENSHOTS") ?: return
        val file = File(output, "$name.png")
        file.parentFile.mkdirs()
        ImageIO.write(rule.onRoot().captureToImage().toAwtImage(), "png", file)
    }

    private fun task(
        id: String,
        type: TransferType,
        name: String,
        size: Long,
        done: Long,
        state: TransferState,
        error: String? = null,
        speed: Long = 0
    ) = TransferTask(
        id = id,
        type = type,
        fileId = "file-$id",
        displayName = name,
        sizeBytes = size,
        transferredBytes = done,
        state = state,
        priority = 0,
        errorMessage = error,
        speedBytesPerSecond = speed,
        createdAt = 1,
        updatedAt = 1,
        completedAt = if (state == TransferState.COMPLETED) 1 else null
    )
}

private val desktopCapabilities = object : PlatformCapabilities {
    override val supportsAutoBackup = false
    override val supportsBackupConditions = false
    override val supportsNotificationSettings = false
    override val detectsMeteredNetworks = false
    override val supportsBackgroundPlayback = false
    override val supportsStartWithComputer = false
    override val requiresPermissions = false
    override val supportsPullToRefresh = false
    override val supportsAppLock = false
    override val supportsScreenCaptureBlocking = false
    override val supportsDynamicColor = false
    override val usesPointerSelection = true
    override val usesRemoteControl = false
}
