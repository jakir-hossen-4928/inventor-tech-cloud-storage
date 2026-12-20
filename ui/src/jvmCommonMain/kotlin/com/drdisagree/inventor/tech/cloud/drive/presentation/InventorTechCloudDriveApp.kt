package com.drdisagree.inventor.tech.cloud.drive.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.getValue
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLocaleList
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drdisagree.inventor.tech.cloud.drive.core.files.PendingShare
import com.drdisagree.inventor.tech.cloud.drive.domain.model.AppLanguage
import com.drdisagree.inventor.tech.cloud.drive.domain.model.AppTheme
import com.drdisagree.inventor.tech.cloud.drive.presentation.applock.LockScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.LocalCompactLayout
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.glass.LocalGlassDialogBackdrop
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.glass.LocalGlassDialogBackdropSlot
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.glass.LocalLiquidGlass
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.glass.glassSource
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.glass.liquidGlassSupported
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.glass.rememberGlassBackdrop
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.SessionBrokenDialog
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.DamagedUploadsDialog
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.UpdateDialog
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.LocalAppVersion
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.LocalUrlOpener
import com.drdisagree.inventor.tech.cloud.drive.presentation.theme.InventorTechCloudDriveTheme
import com.drdisagree.inventor.tech.cloud.drive.presentation.theme.systemDarkTheme
import org.koin.compose.viewmodel.koinViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.common.platformConfiguration
import com.drdisagree.inventor.tech.cloud.drive.presentation.scaffold.MainScaffold

@Composable
fun InventorTechCloudDriveApp(
    pendingShare: PendingShare,
    notificationDestination: String? = null,
    onDestinationHandled: () -> Unit = {},
    viewModel: AppViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> viewModel.onAppStopped()
                Lifecycle.Event.ON_START -> viewModel.onAppStarted()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val darkTheme = when (state.theme) {
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
        AppTheme.SYSTEM -> systemDarkTheme()
    }
    val connection by viewModel.connectionState.collectAsStateWithLifecycle()

    val pendingUpdate by viewModel.pendingUpdate.collectAsStateWithLifecycle()
    val sessionBroken by viewModel.sessionBroken.collectAsStateWithLifecycle()
    val sessionRevoked by viewModel.sessionRevoked.collectAsStateWithLifecycle()
    val damagedUploadNames by viewModel.damagedUploadNames.collectAsStateWithLifecycle()
    val urlOpener = LocalUrlOpener.current

    val systemLocaleList = LocalLocaleList.current
    val targetLocaleList = remember(state.language, systemLocaleList) {
        when (state.language) {
            AppLanguage.SYSTEM -> systemLocaleList
            else -> LocaleList(Locale(state.language.code))
        }
    }
    val layoutDirection = remember(state.language, targetLocaleList) {
        val effective = when (state.language) {
            AppLanguage.SYSTEM -> AppLanguage.fromCode(targetLocaleList.localeList.firstOrNull()?.language)
            else -> state.language
        }
        if (effective.rightToLeft) LayoutDirection.Rtl else LayoutDirection.Ltr
    }

    val systemDefault = remember { java.util.Locale.getDefault() }
    val configuration = platformConfiguration()
    remember(state.language, configuration) {
        java.util.Locale.setDefault(
            when (state.language) {
                AppLanguage.SYSTEM -> systemDefault
                else -> java.util.Locale.forLanguageTag(state.language.code)
            }
        )
        true
    }

    val liquidGlass = state.liquidGlass && liquidGlassSupported

    InventorTechCloudDriveTheme(
        darkTheme = darkTheme,
        themeColor = state.themeColor,
        themeStyle = state.themeStyle,
        pureBlack = state.pureBlack
    ) {
        val dialogBackdrop = if (liquidGlass) rememberGlassBackdrop() else null
        val dialogBackdropSlot = LocalGlassDialogBackdropSlot.current
        SideEffect { dialogBackdropSlot?.value = dialogBackdrop }

        CompositionLocalProvider(
            (LocalLocaleList as ProvidableCompositionLocal<LocaleList>) provides targetLocaleList,
            LocalLayoutDirection provides layoutDirection,
            LocalCompactLayout provides state.compactLayout,
            LocalLiquidGlass provides liquidGlass,
            LocalGlassDialogBackdrop provides dialogBackdrop
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .glassSource(dialogBackdrop)
            ) {
                when {
                    state.loading -> Box(
                        Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    )

                    state.locked -> LockScreen(onUnlocked = viewModel::unlock)

                    else -> MainScaffold(
                        pendingShare = pendingShare,
                        onboardingComplete = state.onboardingComplete,
                        notificationDestination = notificationDestination,
                        onDestinationHandled = onDestinationHandled,
                        onUpdateRequested = { viewModel.checkForUpdate(force = true) },
                        connection = connection,
                        darkTheme = darkTheme,
                        onToggleTheme = { viewModel.toggleTheme(darkTheme) },
                        driveMissing = viewModel.driveMissing
                    )
                }
            }
            if (sessionBroken || sessionRevoked) {
                SessionBrokenDialog(
                    revoked = sessionRevoked && !sessionBroken,
                    onSignInAgain = viewModel::resetSession
                )
            }
            if (damagedUploadNames.isNotEmpty() && !state.loading && !state.locked) {
                DamagedUploadsDialog(
                    fileNames = damagedUploadNames,
                    onDismiss = viewModel::dismissDamagedUploads
                )
            }
            pendingUpdate?.takeIf { !state.loading && !state.locked }?.let { release ->
                UpdateDialog(
                    currentVersion = LocalAppVersion.current,
                    onOpenUrl = urlOpener::open,
                    release = release,
                    onDownload = {
                        viewModel.dismissUpdate()
                        urlOpener.open(release.pageUrl)
                    },
                    onDismiss = viewModel::dismissUpdate
                )
            }
        }
    }
}
