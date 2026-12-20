package com.drdisagree.inventor.tech.cloud.drive.data.remote.telegram

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteFolderTombstone(
    @SerialName("id") val id: String,
    @SerialName("at") val deletedAt: Long,
    @SerialName("m") val mergedInto: String? = null
)
