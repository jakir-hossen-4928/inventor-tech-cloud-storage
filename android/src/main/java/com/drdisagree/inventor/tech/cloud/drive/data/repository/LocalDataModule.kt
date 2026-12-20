package com.drdisagree.inventor.tech.cloud.drive.data.repository

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val localDataModule = module {
    singleOf(::AndroidLocalDataWiper) bind LocalDataWiper::class
}
