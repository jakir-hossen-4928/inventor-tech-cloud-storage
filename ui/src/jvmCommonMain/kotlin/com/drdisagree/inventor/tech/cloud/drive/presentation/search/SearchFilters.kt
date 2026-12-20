package com.drdisagree.inventor.tech.cloud.drive.presentation.search

import com.drdisagree.inventor.tech.cloud.drive.domain.model.FileCategory
import com.drdisagree.inventor.tech.cloud.drive.domain.model.FileSortField
import com.drdisagree.inventor.tech.cloud.drive.domain.model.SortDirection

data class SearchFilters(
    val category: FileCategory? = null,
    val backedUpOnly: Boolean = false,
    val notBackedUpOnly: Boolean = false,
    val minSizeMb: Int? = null,
    val sortField: FileSortField = FileSortField.DATE_MODIFIED,
    val sortDirection: SortDirection = SortDirection.DESCENDING
)
