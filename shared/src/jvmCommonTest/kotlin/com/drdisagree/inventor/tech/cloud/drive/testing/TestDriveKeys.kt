package com.drdisagree.inventor.tech.cloud.drive.testing

import com.drdisagree.inventor.tech.cloud.drive.core.crypto.DriveKeys
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.WrappedKeyRepository
import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.StorageChannelDao
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.StorageChannelEntity
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.SettingsRepository

internal fun testDriveKeys(
    keys: WrappedKeyRepository = unused(),
    settings: SettingsRepository = unused(),
    channelDao: StorageChannelDao = sharedKeyChannels(emptySet())
): DriveKeys = DriveKeys(keys, channelDao, settings)

internal fun sharedKeyChannels(chatIds: Set<Long>): StorageChannelDao =
    object : StorageChannelDao by unused() {
        override suspend fun ownKeyChatIds(): List<Long> = emptyList()
        override suspend fun sharedKeyChatIds(): List<Long> = chatIds.toList()
        override suspend fun shareKeyWithUntouchedDrives() = Unit
        override suspend fun byId(chatId: Long): StorageChannelEntity? = null
    }
