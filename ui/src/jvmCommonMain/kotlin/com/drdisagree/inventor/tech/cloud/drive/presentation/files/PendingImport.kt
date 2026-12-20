package com.drdisagree.inventor.tech.cloud.drive.presentation.files

import com.drdisagree.inventor.tech.cloud.drive.core.files.ImportedFile

data class PendingImport(
    val file: ImportedFile,
    val destination: String?,
    val clashingIds: List<String>
)
