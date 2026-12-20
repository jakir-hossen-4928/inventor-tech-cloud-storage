package com.drdisagree.inventor.tech.cloud.drive.presentation.preview.document

data class SheetContent(
    val name: String,
    val rows: List<List<String>>,
    val truncated: Boolean = false
)
