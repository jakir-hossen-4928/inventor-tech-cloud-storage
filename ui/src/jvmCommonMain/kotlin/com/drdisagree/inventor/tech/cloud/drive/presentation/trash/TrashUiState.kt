package com.drdisagree.inventor.tech.cloud.drive.presentation.trash

import com.drdisagree.inventor.tech.cloud.drive.domain.model.TrashItem
import com.drdisagree.inventor.tech.cloud.drive.presentation.common.UiText

data class TrashUiState(
    val items: List<TrashItem> = emptyList(),
    val rows: List<TrashRow> = emptyList(),
    val selection: Set<String> = emptySet(),
    val autoClearDays: Int = 30,
    val working: UiText? = null,
    val loading: Boolean = true
) {
    val selectionMode: Boolean get() = selection.isNotEmpty()
}
