package com.drdisagree.inventor.tech.cloud.drive.data.repository

interface LocalDataWiper {

    suspend fun wipe()
}
