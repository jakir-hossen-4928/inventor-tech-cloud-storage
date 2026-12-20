package com.drdisagree.inventor.tech.cloud.drive.desktop.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.CredentialCipher
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.FileWrappedKeyRepository
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.KeyBackupCodec
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.PassphraseKdf
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.SecureFileDeleter
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.StreamCrypto
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.TdlibDatabaseKeyProviderImpl
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.WrappedKeyRepository
import com.drdisagree.inventor.tech.cloud.drive.core.dispatchers.DefaultDispatcherProvider
import com.drdisagree.inventor.tech.cloud.drive.core.dispatchers.DispatcherProvider
import com.drdisagree.inventor.tech.cloud.drive.core.files.AppStoragePaths
import com.drdisagree.inventor.tech.cloud.drive.core.files.DownloadWriter
import com.drdisagree.inventor.tech.cloud.drive.core.files.FileImporter
import com.drdisagree.inventor.tech.cloud.drive.core.files.LocalCopyDeleter
import com.drdisagree.inventor.tech.cloud.drive.core.files.PendingShare
import com.drdisagree.inventor.tech.cloud.drive.core.files.SpaceCleanupScheduler
import com.drdisagree.inventor.tech.cloud.drive.core.files.sharedFilesModule
import com.drdisagree.inventor.tech.cloud.drive.core.logging.debugLogModule
import com.drdisagree.inventor.tech.cloud.drive.core.media.ChannelPhotoPreparer
import com.drdisagree.inventor.tech.cloud.drive.core.media.MediaMetadataExtractor
import com.drdisagree.inventor.tech.cloud.drive.core.media.ThumbnailMemoryCache
import com.drdisagree.inventor.tech.cloud.drive.core.media.ThumbnailStore
import com.drdisagree.inventor.tech.cloud.drive.core.network.NetworkMonitor
import com.drdisagree.inventor.tech.cloud.drive.core.permissions.PermissionChecker
import com.drdisagree.inventor.tech.cloud.drive.core.power.PowerMonitor
import com.drdisagree.inventor.tech.cloud.drive.core.proxy.ProxyProbe
import com.drdisagree.inventor.tech.cloud.drive.core.publish.PublishOutboxDrainer
import com.drdisagree.inventor.tech.cloud.drive.core.publish.PublishScheduler
import com.drdisagree.inventor.tech.cloud.drive.core.security.AppLockManager
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.DesktopTelegramClient
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TdlibDatabaseKeyProvider
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramClient
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramPacer
import com.drdisagree.inventor.tech.cloud.drive.core.transfer.BackupResumeScheduler
import com.drdisagree.inventor.tech.cloud.drive.core.transfer.BackupSessionTracker
import com.drdisagree.inventor.tech.cloud.drive.core.transfer.CountingBackupSessionTracker
import com.drdisagree.inventor.tech.cloud.drive.core.transfer.DamagedUploadNotifier
import com.drdisagree.inventor.tech.cloud.drive.core.transfer.MaintenanceScheduler
import com.drdisagree.inventor.tech.cloud.drive.core.transfer.TransferErrorMessages
import com.drdisagree.inventor.tech.cloud.drive.core.transfer.TransferScheduler
import com.drdisagree.inventor.tech.cloud.drive.core.transfer.transferEngineModule
import com.drdisagree.inventor.tech.cloud.drive.core.update.UpdateChecker
import com.drdisagree.inventor.tech.cloud.drive.core.update.UpdateNotices
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_10_11
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_11_12
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_12_13
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_13_14
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_14_15
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_15_16
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_16_17
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_17_18
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_18_19
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_19_20
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_20_21
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_21_22
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_22_23
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_23_24
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_24_25
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_25_26
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_26_27
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_27_28
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_28_29
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_1_2
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_2_3
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_3_4
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_4_5
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_5_6
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_6_7
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_7_8
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_8_9
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.MIGRATION_9_10
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.InventorTechCloudDriveDatabase
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.daosModule
import com.drdisagree.inventor.tech.cloud.drive.data.repository.LocalDataWiper
import com.drdisagree.inventor.tech.cloud.drive.data.repository.repositoryModule
import com.drdisagree.inventor.tech.cloud.drive.desktop.BuildInfo
import com.drdisagree.inventor.tech.cloud.drive.desktop.DesktopPlatformCapabilities
import com.drdisagree.inventor.tech.cloud.drive.desktop.power.DesktopPowerSaveMonitor
import com.drdisagree.inventor.tech.cloud.drive.desktop.crypto.DpapiCredentialCipher
import com.drdisagree.inventor.tech.cloud.drive.desktop.crypto.LocalKeyCredentialCipher
import com.drdisagree.inventor.tech.cloud.drive.desktop.data.DesktopLocalDataWiper
import com.drdisagree.inventor.tech.cloud.drive.desktop.files.DesktopDownloadWriter
import com.drdisagree.inventor.tech.cloud.drive.desktop.files.DesktopFileImporter
import com.drdisagree.inventor.tech.cloud.drive.desktop.files.DesktopLocalCopyDeleter
import com.drdisagree.inventor.tech.cloud.drive.desktop.files.DesktopPendingShare
import com.drdisagree.inventor.tech.cloud.drive.desktop.files.DesktopSpaceCleanupScheduler
import com.drdisagree.inventor.tech.cloud.drive.desktop.files.DesktopStandardFolderPaths
import com.drdisagree.inventor.tech.cloud.drive.desktop.files.DesktopStoragePaths
import com.drdisagree.inventor.tech.cloud.drive.desktop.media.DesktopChannelPhotoPreparer
import com.drdisagree.inventor.tech.cloud.drive.desktop.media.DesktopMediaMetadataExtractor
import com.drdisagree.inventor.tech.cloud.drive.desktop.media.DesktopThumbnailStore
import com.drdisagree.inventor.tech.cloud.drive.desktop.media.ExternalMediaPlayer
import com.drdisagree.inventor.tech.cloud.drive.desktop.media.MediaStreamServer
import com.drdisagree.inventor.tech.cloud.drive.desktop.media.NoopThumbnailMemoryCache
import com.drdisagree.inventor.tech.cloud.drive.desktop.network.DesktopNetworkMonitor
import com.drdisagree.inventor.tech.cloud.drive.desktop.permissions.DesktopPermissionChecker
import com.drdisagree.inventor.tech.cloud.drive.desktop.power.DesktopPowerMonitor
import com.drdisagree.inventor.tech.cloud.drive.desktop.publish.DesktopPublishScheduler
import com.drdisagree.inventor.tech.cloud.drive.desktop.startup.DesktopAutoStart
import com.drdisagree.inventor.tech.cloud.drive.desktop.transfer.DesktopBackupResumeScheduler
import com.drdisagree.inventor.tech.cloud.drive.desktop.transfer.DesktopDamagedUploadNotifier
import com.drdisagree.inventor.tech.cloud.drive.desktop.transfer.DesktopFolderWatcher
import com.drdisagree.inventor.tech.cloud.drive.desktop.transfer.DesktopMaintenanceScheduler
import com.drdisagree.inventor.tech.cloud.drive.desktop.transfer.DesktopTransferErrorMessages
import com.drdisagree.inventor.tech.cloud.drive.desktop.transfer.DesktopTransferScheduler
import com.drdisagree.inventor.tech.cloud.drive.desktop.tray.DesktopBackgroundPolicy
import com.drdisagree.inventor.tech.cloud.drive.domain.usecase.useCaseModule
import com.drdisagree.inventor.tech.cloud.drive.presentation.di.sharedUiModule
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.PlatformCapabilities
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.PowerSaveMonitor
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.StandardFolderPaths
import java.io.File
import kotlinx.coroutines.Dispatchers
import okio.Path.Companion.toOkioPath
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val desktopModule = module {
    includes(
        daosModule,
        repositoryModule,
        useCaseModule,
        sharedFilesModule,
        debugLogModule,
        transferEngineModule,
        sharedUiModule
    )

    singleOf(::DesktopStoragePaths) bind AppStoragePaths::class
    single<CredentialCipher> {
        val os = System.getProperty("os.name").orEmpty().lowercase()
        if (os.contains("win")) DpapiCredentialCipher() else LocalKeyCredentialCipher(get())
    }
    singleOf(::FileWrappedKeyRepository) bind WrappedKeyRepository::class
    singleOf(::TdlibDatabaseKeyProviderImpl) bind TdlibDatabaseKeyProvider::class
    singleOf(::DefaultDispatcherProvider) bind DispatcherProvider::class
    singleOf(::StreamCrypto)
    singleOf(::SecureFileDeleter)
    singleOf(::PassphraseKdf)
    singleOf(::KeyBackupCodec)
    singleOf(::TelegramPacer)
    singleOf(::ProxyProbe)
    singleOf(::AppLockManager)
    single { UpdateChecker(BuildInfo.VERSION) }
    singleOf(::UpdateNotices)
    singleOf(::DesktopPermissionChecker) bind PermissionChecker::class
    singleOf(::DesktopStandardFolderPaths) bind StandardFolderPaths::class
    singleOf(::DesktopPlatformCapabilities) bind PlatformCapabilities::class
    singleOf(::DesktopPowerSaveMonitor) bind PowerSaveMonitor::class
    singleOf(::PublishOutboxDrainer)
    singleOf(::DesktopNetworkMonitor) bind NetworkMonitor::class
    singleOf(::DesktopPowerMonitor) bind PowerMonitor::class
    singleOf(::DesktopTransferErrorMessages) bind TransferErrorMessages::class
    singleOf(::DesktopDamagedUploadNotifier) bind DamagedUploadNotifier::class
    singleOf(::DesktopDownloadWriter) bind DownloadWriter::class
    single { MediaStreamServer() }
    singleOf(::ExternalMediaPlayer)
    singleOf(::DesktopFileImporter) bind FileImporter::class
    singleOf(::DesktopPendingShare) bind PendingShare::class
    singleOf(::DesktopLocalCopyDeleter) bind LocalCopyDeleter::class
    singleOf(::DesktopSpaceCleanupScheduler) bind SpaceCleanupScheduler::class
    singleOf(::DesktopMediaMetadataExtractor) bind MediaMetadataExtractor::class
    singleOf(::DesktopThumbnailStore) bind ThumbnailStore::class
    singleOf(::DesktopChannelPhotoPreparer) bind ChannelPhotoPreparer::class
    singleOf(::NoopThumbnailMemoryCache) bind ThumbnailMemoryCache::class
    singleOf(::CountingBackupSessionTracker) bind BackupSessionTracker::class
    singleOf(::DesktopTransferScheduler) bind TransferScheduler::class
    singleOf(::DesktopBackupResumeScheduler) bind BackupResumeScheduler::class
    singleOf(::DesktopMaintenanceScheduler) bind MaintenanceScheduler::class
    singleOf(::DesktopFolderWatcher)
    singleOf(::DesktopAutoStart)
    singleOf(::DesktopBackgroundPolicy)
    singleOf(::DesktopLocalDataWiper) bind LocalDataWiper::class
    singleOf(::DesktopPublishScheduler) bind PublishScheduler::class
    single<TelegramClient> {
        DesktopTelegramClient(get(), get(), get(), BuildInfo.VERSION)
    }
    single<DataStore<Preferences>> {
        val storagePaths = get<AppStoragePaths>()
        PreferenceDataStoreFactory.createWithPath {
            File(File(storagePaths.filesDir, "datastore"), "settings.preferences_pb")
                .apply { parentFile?.mkdirs() }
                .toOkioPath()
        }
    }
    single<InventorTechCloudDriveDatabase> {
        val storagePaths = get<AppStoragePaths>()
        Room.databaseBuilder<InventorTechCloudDriveDatabase>(
            name = File(storagePaths.filesDir, "inventor-tech-cloud-drive.db").absolutePath
        )
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
                MIGRATION_7_8,
                MIGRATION_8_9,
                MIGRATION_9_10,
                MIGRATION_10_11,
                MIGRATION_11_12,
                MIGRATION_12_13,
                MIGRATION_13_14,
                MIGRATION_14_15,
                MIGRATION_15_16,
                MIGRATION_16_17,
                MIGRATION_17_18,
                MIGRATION_18_19,
                MIGRATION_19_20,
                MIGRATION_20_21,
                MIGRATION_21_22,
                MIGRATION_22_23,
                MIGRATION_23_24,
                MIGRATION_24_25,
                MIGRATION_25_26,
                MIGRATION_26_27,
                MIGRATION_27_28,
                MIGRATION_28_29
            )
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
}
