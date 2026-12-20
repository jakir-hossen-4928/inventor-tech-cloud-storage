package com.drdisagree.inventor.tech.cloud.drive.data.local.dao

import com.drdisagree.inventor.tech.cloud.drive.domain.model.FileCategory

data class CategoryUsage(
    val category: FileCategory,
    val fileCount: Int,
    val totalBytes: Long
)
