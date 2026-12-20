package com.drdisagree.inventor.tech.cloud.drive.data.repository

import com.drdisagree.inventor.tech.cloud.drive.core.crypto.DriveKeys
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramSession
import com.drdisagree.inventor.tech.cloud.drive.data.remote.telegram.ManifestCodec
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.BackupRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.CacheRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.ChannelRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.ExclusionRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.FileRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.KeyBackupRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.PlaybackPositionRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.ProxyRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.SettingsRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.SyncRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.TelegramAuthRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.TransferRepository
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.TrashRepository
import com.drdisagree.inventor.tech.cloud.drive.core.files.MergedFolders
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val repositoryModule = module {
    singleOf(::DriveKeys)
    singleOf(::ManifestCodec)
    singleOf(::ActiveChannel)
    singleOf(::ChannelOwnership)
    singleOf(::FolderOwnershipRepair)
    singleOf(::FileManifestPublisher)
    singleOf(::FolderPathResolver)
    singleOf(::EmptyBackupFolders)
    singleOf(::MergedFolders)
    singleOf(::FolderMerger)
    singleOf(::IndexSnapshot)
    singleOf(::FolderStateSynchronizer)
    singleOf(::SettingsRepositoryImpl) bind SettingsRepository::class
    singleOf(::FileRepositoryImpl) bind FileRepository::class
    singleOf(::TrashRepositoryImpl) bind TrashRepository::class
    singleOf(::TransferRepositoryImpl) bind TransferRepository::class
    singleOf(::BackupRepositoryImpl) bind BackupRepository::class
    singleOf(::ExclusionRepositoryImpl) bind ExclusionRepository::class
    singleOf(::TelegramAuthRepositoryImpl) bind TelegramAuthRepository::class
    singleOf(::TelegramSession)
    singleOf(::ProxyRepositoryImpl) bind ProxyRepository::class
    singleOf(::SyncRepositoryImpl) bind SyncRepository::class
    singleOf(::ChannelRepositoryImpl) bind ChannelRepository::class
    singleOf(::CacheRepositoryImpl) bind CacheRepository::class
    singleOf(::KeyBackupRepositoryImpl) bind KeyBackupRepository::class
    singleOf(::PlaybackPositionRepositoryImpl) bind PlaybackPositionRepository::class
}
