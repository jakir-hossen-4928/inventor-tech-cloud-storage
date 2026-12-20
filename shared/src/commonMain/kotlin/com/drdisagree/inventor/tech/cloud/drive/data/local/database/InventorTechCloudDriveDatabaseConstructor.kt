package com.drdisagree.inventor.tech.cloud.drive.data.local.database

import androidx.room.RoomDatabaseConstructor

@Suppress("KotlinNoActualForExpect")
expect object InventorTechCloudDriveDatabaseConstructor : RoomDatabaseConstructor<InventorTechCloudDriveDatabase> {
    override fun initialize(): InventorTechCloudDriveDatabase
}
