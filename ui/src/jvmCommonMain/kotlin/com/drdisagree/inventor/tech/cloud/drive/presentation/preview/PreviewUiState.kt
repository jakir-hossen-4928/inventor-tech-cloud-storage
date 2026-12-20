package com.drdisagree.inventor.tech.cloud.drive.presentation.preview

import com.drdisagree.inventor.tech.cloud.drive.domain.model.DriveFile

data class PreviewUiState(
    val files: List<DriveFile> = emptyList(),
    val initialIndex: Int = 0,
    val ready: Boolean = false,
    val closed: Boolean = false
)
