package com.drdisagree.inventor.tech.cloud.drive

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import com.drdisagree.inventor.tech.cloud.drive.core.common.AppNotifications
import com.drdisagree.inventor.tech.cloud.drive.core.common.SafeLog
import com.drdisagree.inventor.tech.cloud.drive.core.logging.DebugLogController
import com.drdisagree.inventor.tech.cloud.drive.core.proxy.ProxyFailover
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.ForegroundReconnector
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramClient
import com.drdisagree.inventor.tech.cloud.drive.core.publish.PublishScheduler
import com.drdisagree.inventor.tech.cloud.drive.core.transfer.MaintenanceScheduler
import com.drdisagree.inventor.tech.cloud.drive.core.transfer.MediaStoreWatcher
import com.drdisagree.inventor.tech.cloud.drive.di.appModules
import com.drdisagree.inventor.tech.cloud.drive.data.repository.FolderOwnershipRepair
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.FileRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.SettingsRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.TransferRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.TrashRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin

class InventorTechCloudDriveApplication : Application(), SingletonImageLoader.Factory {

    private val imageLoader: ImageLoader by inject()

    private val appNotifications: AppNotifications by inject()

    private val maintenanceScheduler: MaintenanceScheduler by inject()

    private val settingsRepository: SettingsRepository by inject()

    private val transferRepository: TransferRepository by inject()

    private val fileRepository: FileRepository by inject()

    private val folderOwnershipRepair: FolderOwnershipRepair by inject()

    private val trashRepository: TrashRepository by inject()

    private val mediaStoreWatcher: MediaStoreWatcher by inject()

    private val publishScheduler: PublishScheduler by inject()

    private val proxyFailover: ProxyFailover by inject()

    private val debugLogController: DebugLogController by inject()

    private val telegramClient: TelegramClient by inject()

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun newImageLoader(context: PlatformContext): ImageLoader = imageLoader

    override fun onCreate() {
        super.onCreate()
        SafeLog.verbose = BuildConfig.DEBUG
        startKoin {
            androidContext(this@InventorTechCloudDriveApplication)
            workManagerFactory()
            modules(appModules)
        }
        appNotifications.createChannels()
        mediaStoreWatcher.start()
        proxyFailover.start(applicationScope)
        ForegroundReconnector(
            scope = applicationScope,
            connectionState = { telegramClient.connectionState.value },
            reconnect = telegramClient::reconnect
        ).register(this)
        debugLogController.start(applicationScope, alwaysVerbose = BuildConfig.DEBUG)
        applicationScope.launch {
            transferRepository.recoverOrphanedTransfers()
            fileRepository.sweepImportOrphans()
            folderOwnershipRepair.runOnce()
            folderOwnershipRepair.refileStrayFiles()
            publishScheduler.kick()
            trashRepository.repairTrashTree()
            val prefs = settingsRepository.preferences.first()
            maintenanceScheduler.scheduleAll(
                backupEnabled = prefs.autoBackupEnabled && prefs.backupIntervalHours > 0,
                backupIntervalHours = prefs.backupIntervalHours,
                wifiOnly = prefs.backupWifiOnly,
                chargingOnly = prefs.backupChargingOnly,
                instantBackup = prefs.instantBackupEnabled,
                updateChecks = prefs.updateCheckEnabled
            )
        }
    }
}
