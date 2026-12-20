package com.drdisagree.inventor.tech.cloud.drive.presentation.navigation

import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import org.jetbrains.compose.resources.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.drdisagree.inventor.tech.cloud.drive.resources.Res
import com.drdisagree.inventor.tech.cloud.drive.resources.album_not_in_folder
import com.drdisagree.inventor.tech.cloud.drive.resources.collection_favorites_title
import com.drdisagree.inventor.tech.cloud.drive.presentation.channels.ChannelsScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.collection.CollectionScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.files.FilesScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.gallery.GalleryScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.home.HomeScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.navigateTopLevel
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.LocalPlatformScreens
import com.drdisagree.inventor.tech.cloud.drive.presentation.navigation.NavigationTransitions.isPeerSwitch
import com.drdisagree.inventor.tech.cloud.drive.presentation.navigation.NavigationTransitions.movesForward
import com.drdisagree.inventor.tech.cloud.drive.presentation.note.NoteEditorScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.onboarding.OnboardingScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.search.SearchScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.proxy.ProxyScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.settings.ExclusionsScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.settings.SettingsScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.settings.SettingsSectionScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.settings.SettingsSectionType
import com.drdisagree.inventor.tech.cloud.drive.presentation.transfers.TransfersScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.trash.TrashScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.navigation.components.UnderBottomBar

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Route,
    tabSwitch: TabSwitch,
    modifier: Modifier = Modifier,
    verticalTabMotion: Boolean = false
) {
    val currentEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(currentEntry) { tabSwitch.end() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = {
            val tab = tabSwitch.forward
            when {
                tab != null -> tabEnterFor(verticalTabMotion, tab, rtl)
                isPeerSwitch() -> tabEnterFor(verticalTabMotion, movesForward(), rtl)
                else -> NavigationTransitions.sharedAxisEnter(forward = true, rtl = rtl)
            }
        },
        exitTransition = {
            val tab = tabSwitch.forward
            when {
                tab != null -> tabExitFor(verticalTabMotion, tab, rtl)
                isPeerSwitch() -> tabExitFor(verticalTabMotion, movesForward(), rtl)
                else -> NavigationTransitions.sharedAxisExit(forward = true, rtl = rtl)
            }
        },
        popEnterTransition = {
            val tab = tabSwitch.forward
            when {
                tab != null -> tabEnterFor(verticalTabMotion, tab, rtl)
                isPeerSwitch() -> tabEnterFor(verticalTabMotion, movesForward(), rtl)
                else -> NavigationTransitions.sharedAxisEnter(forward = false, rtl = rtl)
            }
        },
        popExitTransition = {
            val tab = tabSwitch.forward
            when {
                tab != null -> tabExitFor(verticalTabMotion, tab, rtl)
                isPeerSwitch() -> tabExitFor(verticalTabMotion, movesForward(), rtl)
                else -> NavigationTransitions.sharedAxisExit(forward = false, rtl = rtl)
            }
        }
    ) {
        composable<Route.Onboarding> {
            OnboardingScreen(
                onOpenProxy = { navController.navigateOnce(Route.Proxy) },
                onFinished = {
                    navController.navigateOnce(Route.Home) {
                        popUpTo(Route.Onboarding) { inclusive = true }
                    }
                }
            )
        }
        composable<Route.Home> {
            UnderBottomBar {
                HomeScreen(
                    onOpenFile = { id, sequence ->
                        navController.navigateOnce(sequence.routeFor(id))
                    },
                    onOpenFolder = { navController.navigateOnce(Route.Files(it)) },
                    onOpenTransfers = { navController.navigateOnce(Route.Transfers) },
                    onOpenTrash = { navController.navigateOnce(Route.Trash) },
                    onOpenChannels = { navController.navigateOnce(Route.Channels) },
                    onOpenCollection = { navController.navigateOnce(Route.Collection(it.name)) },
                    onOpenAllFiles = {
                        navigateTopLevel(
                            navController,
                            tabSwitch,
                            TopLevelDestination.HOME.ordinal,
                            TopLevelDestination.FILES
                        )
                    },
                    onOpenCategory = { navController.navigateOnce(Route.Search(it.name)) },
                    onOpenRecent = { navController.navigateOnce(Route.Recent) },
                    onOpenBackupSettings = {
                        navController.navigateOnce(
                            Route.SettingsSection(SettingsSectionType.BACKUP.name)
                        )
                    },
                    onOpenSecuritySettings = {
                        navController.navigateOnce(
                            Route.SettingsSection(SettingsSectionType.SECURITY.name)
                        )
                    }
                )
            }
        }
        composable<Route.Recent> {
            com.drdisagree.inventor.tech.cloud.drive.presentation.home.DesktopRecentFiles(
                onOpenFile = { id, sequence -> navController.navigateOnce(sequence.routeFor(id)) }
            )
        }
        composable<Route.Files> { entry ->
            UnderBottomBar {
                val filesRoute = entry.toRoute<Route.Files>()
                val isRoot = filesRoute.folderId == null
                FilesScreen(
                    focusFileId = filesRoute.focusFileId,
                    launchUpload = filesRoute.launchUpload,
                    launchNewFolder = filesRoute.launchNewFolder,
                    onOpenFolder = { navController.navigateOnce(Route.Files(it)) },
                    onOpenCrumb = { folderId ->
                        val route = Route.Files(folderId)
                        if (!navController.popBackStack(route, inclusive = false)) {
                            navController.navigateOnce(route)
                        }
                    },
                    onOpenFile = { id, sequence ->
                        navController.navigateOnce(sequence.routeFor(id))
                    },
                    onOpenSearch = { folderId -> navController.navigateOnce(Route.Search(folderId = folderId)) },
                    onNewNote = { folderId ->
                        navController.navigateOnce(Route.NoteEditor(folderId = folderId))
                    },
                    onEditNote = { fileId, title ->
                        navController.navigateOnce(
                            Route.NoteEditor(fileId = fileId, title = title)
                        )
                    },
                    onBack = if (isRoot) null else ({ navController.popBackStackOnce() }),
                    onReplaceFolder = { survivorId ->
                        navController.navigate(Route.Files(survivorId)) {
                            popUpTo(filesRoute) { inclusive = true }
                        }
                    }
                )
            }
        }
        composable<Route.Gallery> {
            UnderBottomBar {
                val unfiledAlbumName = stringResource(Res.string.album_not_in_folder)
                val favoritesAlbumName = stringResource(Res.string.collection_favorites_title)
                GalleryScreen(
                    onOpenFile = { id, sequence ->
                        navController.navigateOnce(sequence.routeFor(id))
                    },
                    onOpenAlbum = { album ->
                        navController.navigateOnce(
                            Route.GalleryAlbum(
                                folderId = album.folderId,
                                title = if (album.favorites) favoritesAlbumName else album.name ?: unfiledAlbumName,
                                favorites = album.favorites
                            )
                        )
                    },
                    onOpenFolder = { folderId, fileId ->
                        navController.navigateOnce(Route.Files(folderId, fileId))
                    }
                )
            }
        }
        composable<Route.GalleryAlbum> {
            UnderBottomBar {
                GalleryScreen(
                    onOpenFile = { id, sequence ->
                        navController.navigateOnce(sequence.routeFor(id))
                    },
                    onOpenFolder = { folderId, fileId ->
                        navController.navigateOnce(Route.Files(folderId, fileId))
                    },
                    onBack = { navController.popBackStackOnce() }
                )
            }
        }
        composable<Route.Preview>(
            enterTransition = { NavigationTransitions.previewEnter() },
            exitTransition = { NavigationTransitions.fadeThroughExit() },
            popEnterTransition = { NavigationTransitions.fadeThroughEnter() },
            popExitTransition = { NavigationTransitions.previewExit() }
        ) {
            LocalPlatformScreens.current.Preview(
                onBack = { navController.popBackStackOnce() },
                onEditNote = { fileId, title ->
                    navController.navigateOnce(
                        Route.NoteEditor(fileId = fileId, title = title)
                    )
                }
            )
        }
        composable<Route.Transfers> {
            TransfersScreen(onBack = { navController.popBackStackOnce() })
        }
        composable<Route.Search> {
            SearchScreen(
                onBack = { navController.popBackStackOnce() },
                onOpenFile = { id, sequence ->
                    navController.navigateOnce(sequence.routeFor(id))
                },
                onOpenFolder = { folderId, fileId ->
                    navController.navigateOnce(Route.Files(folderId, fileId))
                }
            )
        }
        composable<Route.Collection> {
            CollectionScreen(
                onBack = { navController.popBackStackOnce() },
                onOpenFile = { id, sequence ->
                    navController.navigateOnce(sequence.routeFor(id))
                },
                onOpenFolder = { navController.navigateOnce(Route.Files(it)) }
            )
        }
        composable<Route.NoteEditor> {
            NoteEditorScreen(onBack = { navController.popBackStackOnce() })
        }
        composable<Route.Channels> {
            ChannelsScreen(onBack = { navController.popBackStackOnce() })
        }
        composable<Route.Trash> {
            TrashScreen(onBack = { navController.popBackStackOnce() })
        }
        composable<Route.Settings> {
            UnderBottomBar {
                SettingsScreen(
                    onBack = null,
                    onOpenSection = { section ->
                        navController.navigateOnce(Route.SettingsSection(section.name))
                    }
                )
            }
        }
        composable<Route.SettingsSection> { entry ->
            val route = entry.toRoute<Route.SettingsSection>()
            val section = SettingsSectionType.entries
                .firstOrNull { it.name == route.section }
                ?: SettingsSectionType.ACCOUNT
            SettingsSectionScreen(
                section = section,
                onOpenChannels = { navController.navigateOnce(Route.Channels) },
                onBack = { navController.popBackStackOnce() },
                onOpenExclusions = { navController.navigateOnce(Route.Exclusions) },
                onOpenProxy = { navController.navigateOnce(Route.Proxy) },
                onLoggedOut = {
                    navController.navigateOnce(Route.Onboarding) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable<Route.Exclusions> {
            ExclusionsScreen(onBack = { navController.popBackStackOnce() })
        }
        composable<Route.Proxy> {
            ProxyScreen(onBack = { navController.popBackStackOnce() })
        }
    }
}

private fun tabEnterFor(vertical: Boolean, forward: Boolean, rtl: Boolean) =
    if (vertical) NavigationTransitions.tabEnterVertical(forward)
    else NavigationTransitions.tabEnter(forward, rtl)

private fun tabExitFor(vertical: Boolean, forward: Boolean, rtl: Boolean) =
    if (vertical) NavigationTransitions.tabExitVertical(forward)
    else NavigationTransitions.tabExit(forward, rtl)
