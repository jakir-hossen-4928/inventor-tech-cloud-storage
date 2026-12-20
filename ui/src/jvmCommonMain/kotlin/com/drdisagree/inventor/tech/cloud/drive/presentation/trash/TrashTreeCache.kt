package com.drdisagree.inventor.tech.cloud.drive.presentation.trash

import com.drdisagree.inventor.tech.cloud.drive.domain.model.TrashItem

internal data class TrashTreeCache(
    val children: Map<String, List<TrashItem>> = emptyMap(),
    val counts: Map<String, Int> = emptyMap()
)
