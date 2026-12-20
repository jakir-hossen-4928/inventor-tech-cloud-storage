package com.drdisagree.teledrive.presentation.scaffold

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import com.drdisagree.teledrive.core.telegram.TelegramConnectionState
import com.drdisagree.teledrive.presentation.collection.CollectionType
import com.drdisagree.teledrive.presentation.navigation.Route
import com.drdisagree.teledrive.presentation.navigation.TopLevelDestination
import com.drdisagree.teledrive.presentation.theme.DashboardTokens
import com.drdisagree.teledrive.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private data class DriveDestination(
    val route: Route,
    val label: StringResource,
    val icon: ImageVector
)

private data class NavGroup(
    val label: StringResource,
    val items: List<DriveDestination>
)

private val navGroups = listOf(
    NavGroup(
        Res.string.desktop_section_workspace,
        listOf(
            DriveDestination(Route.Home, Res.string.desktop_dashboard, Icons.Outlined.Dashboard),
            DriveDestination(Route.Files(), Res.string.desktop_my_drive, TopLevelDestination.FILES.icon),
            DriveDestination(Route.Recent, Res.string.settings_recent_files, Icons.Outlined.History),
            DriveDestination(Route.Transfers, Res.string.home_transfer_history, Icons.Outlined.SwapVert)
        )
    ),
    NavGroup(
        Res.string.desktop_section_library,
        listOf(
            DriveDestination(Route.Gallery, Res.string.nav_gallery, TopLevelDestination.GALLERY.icon),
            DriveDestination(
                Route.Collection(CollectionType.FAVORITES.name),
                Res.string.collection_favorites_title,
                CollectionType.FAVORITES.icon
            ),
            DriveDestination(Route.Channels, Res.string.common_storage_channels, Icons.Outlined.CloudQueue),
            DriveDestination(Route.Trash, Res.string.trash, Icons.Outlined.DeleteOutline)
        )
    ),
    NavGroup(
        Res.string.desktop_section_system,
        listOf(
            DriveDestination(Route.Settings, Res.string.nav_settings, TopLevelDestination.SETTINGS.icon)
        )
    )
)

@Composable
internal fun DesktopSidebar(
    destination: NavDestination,
    folderId: String?,
    collectionType: String?,
    settingsSection: String?,
    compact: Boolean,
    connection: TelegramConnectionState,
    onNavigate: (Route) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.background.luminance() < 0.5f
    val width by animateDpAsState(if (compact) 68.dp else 232.dp)
    Row(modifier = Modifier.fillMaxHeight().width(width)) {
        Surface(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            color = colors.surfaceContainerLow
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxHeight()) {
                val showLabels = maxWidth >= 164.dp
                Column(modifier = Modifier.fillMaxHeight()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .padding(horizontal = if (showLabels) 8.dp else 0.dp),
                            horizontalArrangement = if (showLabels) Arrangement.spacedBy(10.dp) else Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painterResource(Res.drawable.inventor_logo),
                                contentDescription = if (showLabels) null else stringResource(Res.string.desktop_app_name),
                                modifier = Modifier.size(30.dp)
                            )
                            if (showLabels) {
                                Column {
                                    Text(
                                        text = stringResource(Res.string.desktop_company_name),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = (-0.2).sp
                                        ),
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(Res.string.desktop_drive_subtitle),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        navGroups.forEachIndexed { index, group ->
                            if (index > 0) {
                                if (showLabels) {
                                    Spacer(Modifier.height(12.dp))
                                } else {
                                    HorizontalDivider(
                                        Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                        color = colors.outlineVariant
                                    )
                                }
                            }
                            if (showLabels) {
                                Text(
                                    text = stringResource(group.label),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        letterSpacing = 0.2.sp
                                    ),
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    maxLines = 1
                                )
                            }
                            for (item in group.items) {
                                val selected = when (item.route) {
                                    is Route.Collection -> collectionType == item.route.type
                                    is Route.SettingsSection -> settingsSection == item.route.section
                                    Route.Gallery -> destination.hasRoute(Route.Gallery::class) ||
                                        destination.hasRoute(Route.GalleryAlbum::class)
                                    Route.Settings -> destination.hasRoute(Route.Settings::class) ||
                                        settingsSection != null ||
                                        destination.hasRoute(Route.Exclusions::class) ||
                                        destination.hasRoute(Route.Proxy::class)
                                    else -> destination.hasRoute(item.route::class)
                                }
                                val label = stringResource(item.label)
                                Surface(
                                    selected = selected,
                                    onClick = {
                                        if (!selected || (item.route is Route.Files && folderId != null)) {
                                            onNavigate(item.route)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.small,
                                    color = if (selected) {
                                        DashboardTokens.accent(dark).copy(alpha = if (dark) 0.14f else 0.08f)
                                    } else {
                                        Color.Transparent
                                    },
                                    border = if (selected) {
                                        BorderStroke(
                                            1.dp,
                                            DashboardTokens.accent(dark).copy(alpha = if (dark) 0.28f else 0.20f)
                                        )
                                    } else null,
                                    contentColor = if (selected) {
                                        colors.onSurface
                                    } else {
                                        DashboardTokens.ink2(dark)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .height(36.dp)
                                            .padding(horizontal = if (showLabels) 10.dp else 0.dp),
                                        horizontalArrangement = if (showLabels) Arrangement.spacedBy(10.dp) else Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            item.icon,
                                            contentDescription = if (showLabels) null else label,
                                            modifier = Modifier.size(17.dp),
                                            tint = if (selected) DashboardTokens.accent(dark) else colors.onSurfaceVariant
                                        )
                                        if (showLabels) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                                                    fontSize = 13.5.sp
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.outlineVariant)
                    val status = stringResource(
                        when (connection) {
                            TelegramConnectionState.READY -> Res.string.home_status_connected
                            TelegramConnectionState.CONNECTING -> Res.string.home_status_connecting
                            TelegramConnectionState.UPDATING -> Res.string.home_status_syncing
                            TelegramConnectionState.WAITING_FOR_NETWORK -> Res.string.home_status_offline
                        }
                    )
                    val dotColor = when (connection) {
                        TelegramConnectionState.READY -> DashboardTokens.live(dark)
                        TelegramConnectionState.WAITING_FOR_NETWORK -> DashboardTokens.warn(dark)
                        else -> DashboardTokens.accent(dark)
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        shape = MaterialTheme.shapes.small,
                        color = DashboardTokens.soft(dark),
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = if (showLabels) 10.dp else 0.dp, vertical = 8.dp),
                            horizontalArrangement = if (showLabels) Arrangement.spacedBy(8.dp) else Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            if (showLabels) {
                                Text(
                                    text = status,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                    color = DashboardTokens.ink2(dark),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
        VerticalDivider(color = colors.outlineVariant)
    }
}
