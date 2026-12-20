package com.drdisagree.inventor.tech.cloud.drive.presentation.files

import com.drdisagree.inventor.tech.cloud.drive.core.files.ImportSource

data class FolderConflict(
    val names: List<String>,
    val renamed: Map<String, String>,
    val sources: List<ImportSource>,
    val target: String?
)
