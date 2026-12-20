package com.drdisagree.inventor.tech.cloud.drive.presentation.common

import com.drdisagree.inventor.tech.cloud.drive.domain.model.DriveFile
import com.drdisagree.inventor.tech.cloud.drive.domain.model.FileSortField

fun DriveFile.dateFor(field: FileSortField): Long = when (field) {
    FileSortField.DATE_ADDED -> addedAt
    FileSortField.DATE_TAKEN -> createdAt
    else -> modifiedAt
}
