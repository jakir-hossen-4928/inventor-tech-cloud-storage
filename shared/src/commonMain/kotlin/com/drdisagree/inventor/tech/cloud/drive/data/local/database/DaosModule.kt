package com.drdisagree.inventor.tech.cloud.drive.data.local.database

import org.koin.dsl.module

val daosModule = module {
    single { get<InventorTechCloudDriveDatabase>().storageChannelDao() }
    single { get<InventorTechCloudDriveDatabase>().fileDao() }
    single { get<InventorTechCloudDriveDatabase>().folderDao() }
    single { get<InventorTechCloudDriveDatabase>().transferDao() }
    single { get<InventorTechCloudDriveDatabase>().backupDao() }
    single { get<InventorTechCloudDriveDatabase>().exclusionDao() }
    single { get<InventorTechCloudDriveDatabase>().thumbnailDao() }
    single { get<InventorTechCloudDriveDatabase>().cacheDao() }
    single { get<InventorTechCloudDriveDatabase>().pendingDeleteDao() }
    single { get<InventorTechCloudDriveDatabase>().filePartDao() }
    single { get<InventorTechCloudDriveDatabase>().proxyDao() }
    single { get<InventorTechCloudDriveDatabase>().folderTombstoneDao() }
    single { get<InventorTechCloudDriveDatabase>().playbackPositionDao() }
}
