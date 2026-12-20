package com.drdisagree.inventor.tech.cloud.drive.data.mapper

import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.FolderWithCount
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.FolderEntity
import com.drdisagree.inventor.tech.cloud.drive.domain.model.DriveFolder

fun FolderEntity.toDomain(): DriveFolder = DriveFolder(
    id = id,
    parentId = parentId,
    name = name,
    isHidden = isHidden,
    isArchived = isArchived,
    isFavorite = isFavorite,
    isAvailableOffline = isAvailableOffline,
    icon = icon,
    trashedAt = trashedAt,
    createdAt = createdAt,
    modifiedAt = modifiedAt
)

fun FolderWithCount.toDomain(): DriveFolder = folder.toDomain().copy(
    fileCount = fileCount,
    folderCount = folderCount
)
