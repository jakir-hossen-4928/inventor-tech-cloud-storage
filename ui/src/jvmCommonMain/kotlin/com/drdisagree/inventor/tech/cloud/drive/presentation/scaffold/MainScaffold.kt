package com.drdisagree.inventor.tech.cloud.drive.presentation.scaffold

import com.drdisagree.inventor.tech.cloud.drive.presentation.navigation.TabSwitch
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.toRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass
import com.drdisagree.inventor.tech.cloud.drive.core.common.NotificationDestinations
import com.drdisagree.inventor.tech.cloud.drive.core.files.PendingShare
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.glass.LocalLiquidGlass
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.glass.glassSource
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.glass.rememberGlassBackdrop
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.enterFromSideOnly
import com.drdisagree.inventor.tech.cloud.drive.presentation.files.fab.FilesFabHost
import com.drdisagree.inventor.tech.cloud.drive.presentation.files.fab.FilesFabState
import com.drdisagree.inventor.tech.cloud.drive.presentation.files.fab.LocalFilesFab
import com.drdisagree.inventor.tech.cloud.drive.presentation.navigation.AppNavHost
import com.drdisagree.inventor.tech.cloud.drive.presentation.navigation.BottomBarHeight
import com.drdisagree.inventor.tech.cloud.drive.presentation.navigation.LocalBottomBarHeight
import com.drdisagree.inventor.tech.cloud.drive.presentation.navigation.Route
import com.drdisagree.inventor.tech.cloud.drive.presentation.navigation.TopLevelDestination
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.stringResource
import com.drdisagree.inventor.tech.cloud.drive.presentation.DpRect
import com.drdisagree.inventor.tech.cloud.drive.presentation.navigateTopLevel
import com.drdisagree.inventor.tech.cloud.drive.presentation.navigation.navigateOnce
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.LocalPlatformCapabilities
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramConnectionState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth

@Composable
internal fun MainScaffold(
    pendingShare: PendingShare,
    onboardingComplete: Boolean,
    notificationDestination: String?,
    onDestinationHandled: () -> Unit,
    onUpdateRequested: () -> Unit,
    driveMissing: Flow<Unit>,
    connection: TelegramConnectionState,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()
    val tabSwitch = remember { TabSwitch() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    val useRail = windowSizeClass.isWidthAtLeastBreakpoint(
        WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND
    )
    val isTopLevel = TopLevelDestination.entries.any { destination ->
        currentDestination.belongsTo(destination, useRail)
    }

    val startDestination: Route = if (onboardingComplete) Route.Home else Route.Onboarding

    LaunchedEffect(Unit) {
        driveMissing.collect {
            val graphReady = withTimeoutOrNull(NAV_READY_TIMEOUT_MS.milliseconds) {
                while (navController.currentBackStackEntry == null) delay(NAV_READY_POLL_MS.milliseconds)
                true
            } == true
            if (graphReady) navController.navigate(Route.Channels)
        }
    }

    LaunchedEffect(onboardingComplete) {
        if (onboardingComplete) return@LaunchedEffect
        val graphReady = withTimeoutOrNull(NAV_READY_TIMEOUT_MS.milliseconds) {
            while (navController.currentBackStackEntry == null) delay(NAV_READY_POLL_MS.milliseconds)
            true
        } == true
        if (!graphReady) return@LaunchedEffect
        if (navController.currentDestination?.hasRoute(Route.Onboarding::class) == true) {
            return@LaunchedEffect
        }
        navController.navigate(Route.Onboarding) { popUpTo(0) { inclusive = true } }
    }

    LaunchedEffect(notificationDestination, onboardingComplete) {
        val target = notificationDestination ?: return@LaunchedEffect
        if (!onboardingComplete) return@LaunchedEffect

        val graphReady = withTimeoutOrNull(NAV_READY_TIMEOUT_MS.milliseconds) {
            while (navController.currentBackStackEntry == null) delay(NAV_READY_POLL_MS.milliseconds)
            true
        } == true
        if (!graphReady) return@LaunchedEffect

        when (target) {
            NotificationDestinations.TRANSFERS -> navController.navigate(Route.Transfers)
            NotificationDestinations.FILES -> navController.navigate(Route.Files())
            NotificationDestinations.NOTE -> navController.navigate(
                Route.NoteEditor(sharedText = pendingShare.text.value)
            )

            NotificationDestinations.UPDATE -> onUpdateRequested()

            else -> Unit
        }
        onDestinationHandled()
    }

    val desktop = LocalPlatformCapabilities.current.usesPointerSelection
    var sidebarExpanded by rememberSaveable { androidx.compose.runtime.mutableStateOf<Boolean?>(null) }
    val sidebarCompact = !(sidebarExpanded ?: useRail)
    val showDesktopChrome = desktop && currentDestination != null &&
        !currentDestination.hasRoute(Route.Onboarding::class) &&
        !currentDestination.hasRoute(Route.Preview::class) &&
        !currentDestination.hasRoute(Route.NoteEditor::class)
    val inFiles = currentDestination?.hasRoute(Route.Files::class) == true
    val showRail = !desktop && useRail && isTopLevel
    val filesFab = remember { FilesFabState() }
    val railSide = if (LocalLayoutDirection.current == LayoutDirection.Rtl) 1 else -1
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (showDesktopChrome) {
            DesktopSidebar(
                destination = currentDestination,
                folderId = backStackEntry
                    ?.takeIf { currentDestination.hasRoute(Route.Files::class) }
                    ?.toRoute<Route.Files>()?.folderId,
                collectionType = backStackEntry
                    ?.takeIf { currentDestination.hasRoute(Route.Collection::class) }
                    ?.toRoute<Route.Collection>()?.type,
                settingsSection = backStackEntry
                    ?.takeIf { currentDestination.hasRoute(Route.SettingsSection::class) }
                    ?.toRoute<Route.SettingsSection>()?.section,
                compact = sidebarCompact,
                connection = connection,
                onNavigate = { route ->
                    val topLevel = TopLevelDestination.entries.find { it.route == route }
                    if (route is Route.Files && currentDestination.hasRoute(Route.Files::class)) {
                        navController.navigateOnce(route) {
                            popUpTo(Route.Home)
                            launchSingleTop = true
                        }
                    } else if (topLevel != null) {
                        val from = TopLevelDestination.entries.indexOfFirst {
                            currentDestination.belongsTo(it, true)
                        }
                        navigateTopLevel(navController, tabSwitch, from, topLevel)
                    } else {
                        navController.navigateOnce(route) { launchSingleTop = true }
                    }
                }
            )
        }
        AnimatedVisibility(
            visible = showRail,
            enter = expandHorizontally(railSizeSpec(), expandFrom = Alignment.Start) +
                    slideInHorizontally(barSlideSpec()) { width -> railSide * width },
            exit = shrinkHorizontally(railSizeSpec(), shrinkTowards = Alignment.Start) +
                    slideOutHorizontally(barSlideSpec()) { width -> railSide * width }
        ) {
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.enterFromSideOnly()
            ) {
                TopLevelDestination.entries.forEach { destination ->
                    val selected =
                        currentDestination.belongsTo(destination, useRail)
                    NavigationRailItem(
                        selected = selected,
                        onClick = {
                            if (currentDestination?.hasRoute(destination.route::class) != true) {
                                val from = TopLevelDestination.entries.indexOfFirst {
                                    currentDestination.belongsTo(it, useRail)
                                }
                                navigateTopLevel(navController, tabSwitch, from, destination)
                            }
                        },
                        icon = {
                            Icon(
                                if (selected) destination.selectedIcon else destination.icon,
                                contentDescription = stringResource(destination.labelRes)
                            )
                        },
                        label = { Text(stringResource(destination.labelRes)) }
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            if (showDesktopChrome) {
                DesktopCommandBar(
                    onToggleSidebar = { sidebarExpanded = sidebarCompact },
                    onSearch = { navController.navigateOnce(Route.Search(query = it)) },
                    onUpload = if (inFiles) filesFab.binding?.onAddFiles else ({
                        navController.navigateOnce(Route.Files(launchUpload = true)) {
                            popUpTo(Route.Home)
                            launchSingleTop = true
                        }
                    }),
                    onNewFolder = if (inFiles) filesFab.binding?.onNewFolder else ({
                        navController.navigateOnce(Route.Files(launchNewFolder = true)) {
                            popUpTo(Route.Home)
                            launchSingleTop = true
                        }
                    }),
                    onUploadFolder = if (inFiles) filesFab.binding?.onAddFolder else null,
                    onNewNote = if (inFiles) filesFab.binding?.onNewNote else null,
                    darkTheme = darkTheme,
                    onToggleTheme = onToggleTheme,
                    onSettings = {
                        if (!currentDestination.hasRoute(Route.Settings::class)) {
                            navController.navigateOnce(Route.Settings) { launchSingleTop = true }
                        }
                    }
                )
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                val navBackdrop = if (LocalLiquidGlass.current) rememberGlassBackdrop() else null
                CompositionLocalProvider(
                    LocalBottomBarHeight provides if (desktop || showRail) 0.dp else BottomBarHeight,
                    LocalFilesFab provides filesFab
                ) {
                    AppNavHost(
                        navController = navController,
                        startDestination = startDestination,
                        tabSwitch = tabSwitch,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (showRail) {
                                    Modifier.consumeWindowInsets(
                                        WindowInsets.systemBars.union(WindowInsets.displayCutout)
                                            .only(WindowInsetsSides.Start)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .glassSource(navBackdrop),
                        verticalTabMotion = desktop || useRail
                    )
                }
                if (!desktop && !useRail) {
                    var navSlots by remember { mutableStateOf(emptyMap<Int, DpRect>()) }
                    val topLevelIndex = TopLevelDestination.entries.indexOfFirst { destination ->
                        currentDestination.belongsTo(destination, useRail)
                    }
                    var selectedNavIndex by remember { mutableIntStateOf(0) }
                    LaunchedEffect(topLevelIndex) {
                        if (topLevelIndex >= 0) selectedNavIndex = topLevelIndex
                    }
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isTopLevel,
                        enter = slideInVertically(barSlideSpec()) { height -> height } +
                                fadeIn(tween(BAR_SLIDE_MS)),
                        exit = slideOutVertically(barSlideSpec()) { height -> height } +
                                fadeOut(tween(BAR_SLIDE_MS)),
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        FloatingNavigationBar(
                            backdrop = navBackdrop,
                            selectedIndex = selectedNavIndex,
                            onNavigate = {
                                navigateTopLevel(navController, tabSwitch, selectedNavIndex, it)
                            },
                            slots = navSlots,
                            onSlotMeasured = { index, slot ->
                                if (navSlots[index] != slot) navSlots = navSlots + (index to slot)
                            }
                        )
                    }
                }
                NoticeHost(
                    bottomInset = if (!desktop && !useRail && isTopLevel) BottomBarHeight else 0.dp,
                    backdrop = navBackdrop,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
                if (!desktop) FilesFabHost(
                    state = filesFab,
                    onFilesScreen = currentDestination?.hasRoute(Route.Files::class) == true,
                    navigationKey = backStackEntry?.id
                )
            }
        }
    }
}

/** One spec for both directions so the bar leaves exactly the way it arrives. */
private fun railSizeSpec() = tween<IntSize>(
    durationMillis = BAR_SLIDE_MS,
    easing = FastOutSlowInEasing
)

private fun barSlideSpec() = tween<IntOffset>(
    durationMillis = BAR_SLIDE_MS,
    easing = FastOutSlowInEasing
)

private fun NavDestination?.belongsTo(destination: TopLevelDestination, rail: Boolean): Boolean {
    if (this == null) return false
    if (hasRoute(destination.route::class)) return true
    return when (destination) {
        TopLevelDestination.GALLERY -> hasRoute(Route.GalleryAlbum::class)
        TopLevelDestination.SETTINGS -> rail && (
                hasRoute(Route.SettingsSection::class) ||
                        hasRoute(Route.Channels::class) ||
                        hasRoute(Route.Exclusions::class) ||
                        hasRoute(Route.Proxy::class)
                )

        else -> false
    }
}

private const val BAR_SLIDE_MS = 450

private const val NAV_READY_TIMEOUT_MS = 5_000L
private const val NAV_READY_POLL_MS = 50L
