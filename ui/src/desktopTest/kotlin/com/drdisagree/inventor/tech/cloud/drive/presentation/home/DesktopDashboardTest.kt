package com.drdisagree.inventor.tech.cloud.drive.presentation.home

import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onRoot
import androidx.navigation.NavDestination
import androidx.navigation.compose.ComposeNavigator
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramConnectionState
import com.drdisagree.inventor.tech.cloud.drive.presentation.scaffold.DesktopSidebar
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.LocalPlatformCapabilities
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.PlatformCapabilities
import com.drdisagree.inventor.tech.cloud.drive.presentation.settings.SettingsScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.settings.SettingsSectionType
import com.drdisagree.inventor.tech.cloud.drive.presentation.theme.InventorTechCloudDriveTheme
import com.drdisagree.inventor.tech.cloud.drive.presentation.theme.enterprise
import java.io.File
import javax.imageio.ImageIO
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.drdisagree.inventor.tech.cloud.drive.domain.model.DriveFolder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.drdisagree.inventor.tech.cloud.drive.presentation.scaffold.DesktopCommandBar

class DesktopDashboardTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun dashboardUsesDriveDataAndForwardsFolderAndSearchActions() {
        val folder = DriveFolder(
            id = "engineering",
            parentId = null,
            name = "Engineering",
            isHidden = false,
            isArchived = false,
            isFavorite = false,
            trashedAt = null,
            createdAt = 0,
            modifiedAt = 0
        )
        var openedFolder: String? = null
        var search: String? = null
        var newFolderRequests = 0
        val narrow = mutableStateOf(false)
        rule.setContent {
            var compact by remember { mutableStateOf(false) }
            var dark by remember { mutableStateOf(false) }
            // The real theme entry point: it is what provides LocalEnterpriseColors, so the
            // fixture cannot drift from the shipped sidebar/command bar colours.
            CompositionLocalProvider(LocalPlatformCapabilities provides desktopCapabilities) {
                InventorTechCloudDriveTheme(darkTheme = dark) {
                    val size = if (narrow.value) Modifier.width(520.dp).fillMaxHeight() else Modifier.fillMaxSize()
                    Surface(size, color = MaterialTheme.colorScheme.background) {
                        Row {
                            DesktopSidebar(
                                destination = NavDestination(ComposeNavigator()),
                                folderId = null,
                                collectionType = null,
                                settingsSection = null,
                                compact = compact,
                                connection = TelegramConnectionState.READY,
                                onNavigate = {}
                            )
                            Column(Modifier.weight(1f)) {
                                DesktopCommandBar(
                                    onToggleSidebar = { compact = !compact },
                                    onSearch = { search = it },
                                    onUpload = {},
                                    onNewFolder = { newFolderRequests++ },
                                    darkTheme = dark,
                                    onToggleTheme = { dark = !dark },
                                    onSettings = {}
                                )
                                DesktopDashboard(
                                    state = HomeUiState(
                                        loading = false,
                                        connection = TelegramConnectionState.READY,
                                        totalFiles = 24,
                                        activeTransferCount = 3
                                    ),
                                    folders = listOf(folder),
                                    onOpenAllFiles = {},
                                    onOpenFolder = { openedFolder = it },
                                    onOpenFile = { _, _ -> },
                                    onDownload = {},
                                    onOpenTransfers = {},
                                    onOpenChannels = {},
                                    onLock = {},
                                    snackbarHost = {},
                                    details = {}
                                )
                            }
                        }
                    }
                }
            }
        }

        rule.onNodeWithText("24").assertExists()
        rule.onNodeWithText("3").assertExists()
        rule.onNodeWithText("New folder").performClick()
        saveScreenshot("dashboard-light-fixture")
        assertSidebarFollowsTheme(dark = false)
        rule.onNodeWithContentDescription("Switch light or dark theme").performClick()
        saveScreenshot("dashboard-dark-fixture")
        assertSidebarFollowsTheme(dark = true)
        rule.onNodeWithContentDescription("Toggle navigation sidebar").performClick()
        rule.onNodeWithContentDescription("My Drive").assertExists()
        saveScreenshot("dashboard-collapsed-fixture")
        rule.onNodeWithContentDescription("Toggle navigation sidebar").performClick()
        rule.onNodeWithText("My Drive").assertExists()
        rule.onNodeWithText("Engineering").performClick()
        rule.onNode(hasSetTextAction()).performTextInput("  design  ")
        rule.onNodeWithContentDescription("Search files and folders").performClick()

        assertEquals("engineering", openedFolder)
        assertEquals("design", search)

        rule.runOnIdle { narrow.value = true }
        rule.onNodeWithContentDescription("More actions").performClick()
        rule.onNodeWithText("Upload").assertExists()
        rule.onNodeWithText("New folder").performClick()
        assertEquals(2, newFolderRequests)
        rule.onNodeWithContentDescription("More actions").performClick()
        rule.onNodeWithText("Switch light or dark theme").performClick()
        rule.onNodeWithText("Company Drive").assertExists()
    }

    @Test
    fun settingsSectionsRemainActionableOnDesktop() {
        var opened: SettingsSectionType? = null
        rule.setContent {
            CompositionLocalProvider(LocalPlatformCapabilities provides desktopCapabilities) {
                MaterialTheme(colorScheme = androidx.compose.material3.lightColorScheme().enterprise(false, true)) {
                    SettingsScreen(onBack = null, onOpenSection = { opened = it })
                }
            }
        }
        rule.onNodeWithText("Settings").assertExists()
        saveScreenshot("settings-light-fixture")
        rule.onNodeWithText("Appearance").performClick()
        assertEquals(SettingsSectionType.APPEARANCE, opened)
    }

    /**
     * The sidebar is the surface that keeps the previous theme's colours when a component reads
     * tokens outside [InventorTechCloudDriveTheme], so it is sampled directly instead of trusted to a screenshot.
     */
    private fun assertSidebarFollowsTheme(dark: Boolean) {
        val luminance = rule.onRoot().captureToImage().toPixelMap()[205, 455].luminance()
        assertTrue(
            "sidebar luminance $luminance does not match dark=$dark",
            if (dark) luminance < 0.25f else luminance > 0.6f
        )
    }

    private fun saveScreenshot(name: String) {
        val output = System.getenv("INVENTOR_TECH_QA_SCREENSHOTS") ?: return
        val file = File(output, "$name.png")
        file.parentFile.mkdirs()
        ImageIO.write(rule.onRoot().captureToImage().toAwtImage(), "png", file)
    }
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
