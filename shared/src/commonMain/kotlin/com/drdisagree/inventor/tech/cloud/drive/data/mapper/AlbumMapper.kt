package com.drdisagree.inventor.tech.cloud.drive.data.mapper

import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.AlbumSummary
import com.drdisagree.inventor.tech.cloud.drive.domain.model.MediaAlbum

fun AlbumSummary.toDomain(): MediaAlbum = MediaAlbum(
    folderId = folderId,
    name = name,
    itemCount = itemCount,
    coverFileId = coverFileId,
    latestAt = latestAt
)
