package com.drdisagree.inventor.tech.cloud.drive.presentation

import com.drdisagree.inventor.tech.cloud.drive.presentation.di.sharedUiModule
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.AndroidPlatformCapabilities
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.AndroidPowerSaveMonitor
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.AndroidStandardFolderPaths
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.PlatformCapabilities
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.PowerSaveMonitor
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.StandardFolderPaths
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val presentationModule = module {
    singleOf(::AndroidStandardFolderPaths) bind StandardFolderPaths::class
    singleOf(::AndroidPlatformCapabilities) bind PlatformCapabilities::class
    singleOf(::AndroidPowerSaveMonitor) bind PowerSaveMonitor::class
    includes(sharedUiModule)
}
