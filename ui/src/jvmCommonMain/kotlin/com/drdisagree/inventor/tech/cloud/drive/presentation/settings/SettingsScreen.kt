package com.drdisagree.inventor.tech.cloud.drive.presentation.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.IconTooltip
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.VerticalScrollbar
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.glass.GlassScaffold
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.glass.GlassToolbarItem
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.glass.GlassToolbarTitle
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.liftedTopAppBarColors
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.rememberToolbarLift
import com.drdisagree.inventor.tech.cloud.drive.presentation.navigation.LocalBottomBarInset
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.LocalPlatformCapabilities
import com.drdisagree.inventor.tech.cloud.drive.presentation.settings.components.SectionRow
import com.drdisagree.inventor.tech.cloud.drive.resources.Res
import com.drdisagree.inventor.tech.cloud.drive.resources.common_back
import com.drdisagree.inventor.tech.cloud.drive.resources.settings
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: (() -> Unit)?,
    onOpenSection: (SettingsSectionType) -> Unit
) {
    val scrollState = rememberScrollState()
    val lifted by rememberToolbarLift(scrollState)

    GlassScaffold(
        topBar = {
            TopAppBar(
                colors = liftedTopAppBarColors(lifted),
                title = {
                    GlassToolbarTitle { Text(stringResource(Res.string.settings)) }
                },
                navigationIcon = {
                    onBack?.let {
                        GlassToolbarItem {
                            IconTooltip(label = stringResource(Res.string.common_back)) {
                                IconButton(onClick = it) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(Res.string.common_back)
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                Spacer(Modifier.height(padding.calculateTopPadding() + 8.dp))
                val capabilities = LocalPlatformCapabilities.current
                val hiddenSections = buildSet {
                    if (!capabilities.supportsAutoBackup) add(SettingsSectionType.BACKUP)
                    if (!capabilities.requiresPermissions) add(SettingsSectionType.PERMISSIONS)
                    if (!capabilities.supportsNotificationSettings) add(SettingsSectionType.NOTIFICATIONS)
                }
                val groups = SECTION_GROUPS
                    .map { group -> group.filterNot { it in hiddenSections } }
                    .filter { it.isNotEmpty() }
                BoxWithConstraints {
                    val columns = if (capabilities.usesPointerSelection && maxWidth >= 760.dp) 2 else 1
                    Column(verticalArrangement = Arrangement.spacedBy(GROUP_GAP)) {
                        for (groupsRow in groups.chunked(columns)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(if (columns == 2) 16.dp else 0.dp)) {
                                for (group in groupsRow) {
                                    Column(Modifier.weight(1f)) {
                                        SettingsGroup {
                                            group.forEach { section ->
                                                add { SectionRow(section = section, onClick = { onOpenSection(section) }) }
                                            }
                                        }
                                    }
                                }
                                repeat(columns - groupsRow.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
                Spacer(
                    Modifier.height(
                        24.dp + padding.calculateBottomPadding() + LocalBottomBarInset.current
                    )
                )
            }
            VerticalScrollbar(scrollState, PaddingValues(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding()))
        }
    }
}

private val SECTION_GROUPS = listOf(
    listOf(SettingsSectionType.ACCOUNT, SettingsSectionType.BACKUP, SettingsSectionType.STORAGE),
    listOf(
        SettingsSectionType.APPEARANCE,
        SettingsSectionType.PLAYBACK,
        SettingsSectionType.NOTIFICATIONS
    ),
    listOf(
        SettingsSectionType.SECURITY,
        SettingsSectionType.PERMISSIONS,
        SettingsSectionType.ADVANCED
    ),
    listOf(SettingsSectionType.ABOUT)
)

private val GROUP_GAP = 16.dp
