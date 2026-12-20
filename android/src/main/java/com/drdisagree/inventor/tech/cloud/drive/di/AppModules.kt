package com.drdisagree.inventor.tech.cloud.drive.di

import com.drdisagree.inventor.tech.cloud.drive.core.common.commonModule
import com.drdisagree.inventor.tech.cloud.drive.core.crypto.cryptoModule
import com.drdisagree.inventor.tech.cloud.drive.core.dispatchers.dispatchersModule
import com.drdisagree.inventor.tech.cloud.drive.core.files.filesModule
import com.drdisagree.inventor.tech.cloud.drive.core.files.sharedFilesModule
import com.drdisagree.inventor.tech.cloud.drive.core.logging.debugLogModule
import com.drdisagree.inventor.tech.cloud.drive.core.media.mediaModule
import com.drdisagree.inventor.tech.cloud.drive.core.network.networkModule
import com.drdisagree.inventor.tech.cloud.drive.core.power.powerModule
import com.drdisagree.inventor.tech.cloud.drive.core.permissions.permissionsModule
import com.drdisagree.inventor.tech.cloud.drive.core.proxy.proxyModule
import com.drdisagree.inventor.tech.cloud.drive.core.publish.publishModule
import com.drdisagree.inventor.tech.cloud.drive.core.security.securityModule
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.telegramModule
import com.drdisagree.inventor.tech.cloud.drive.core.transfer.transferEngineModule
import com.drdisagree.inventor.tech.cloud.drive.core.transfer.transferModule
import com.drdisagree.inventor.tech.cloud.drive.core.update.updateModule
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.daosModule
import com.drdisagree.inventor.tech.cloud.drive.data.local.database.databaseModule
import com.drdisagree.inventor.tech.cloud.drive.data.local.preferences.preferencesModule
import com.drdisagree.inventor.tech.cloud.drive.data.repository.localDataModule
import com.drdisagree.inventor.tech.cloud.drive.data.repository.repositoryModule
import com.drdisagree.inventor.tech.cloud.drive.domain.usecase.useCaseModule
import com.drdisagree.inventor.tech.cloud.drive.presentation.presentationModule

val appModules = listOf(
    commonModule,
    cryptoModule,
    dispatchersModule,
    filesModule,
    mediaModule,
    networkModule,
    powerModule,
    permissionsModule,
    proxyModule,
    publishModule,
    securityModule,
    telegramModule,
    transferModule,
    updateModule,
    databaseModule,
    daosModule,
    preferencesModule,
    repositoryModule,
    localDataModule,
    sharedFilesModule,
    debugLogModule,
    transferEngineModule,
    useCaseModule,
    presentationModule
)
