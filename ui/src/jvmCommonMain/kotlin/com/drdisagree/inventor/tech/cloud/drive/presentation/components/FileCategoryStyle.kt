package com.drdisagree.inventor.tech.cloud.drive.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.stringResource
import com.drdisagree.inventor.tech.cloud.drive.resources.Res
import com.drdisagree.inventor.tech.cloud.drive.resources.common_category_apps
import com.drdisagree.inventor.tech.cloud.drive.resources.common_category_archives
import com.drdisagree.inventor.tech.cloud.drive.resources.common_category_audio
import com.drdisagree.inventor.tech.cloud.drive.resources.common_category_books
import com.drdisagree.inventor.tech.cloud.drive.resources.common_category_documents
import com.drdisagree.inventor.tech.cloud.drive.resources.common_category_other
import com.drdisagree.inventor.tech.cloud.drive.resources.common_category_photos
import com.drdisagree.inventor.tech.cloud.drive.resources.common_category_videos
import com.drdisagree.inventor.tech.cloud.drive.domain.model.FileCategory
import com.drdisagree.inventor.tech.cloud.drive.presentation.theme.ChartPalette
import com.drdisagree.inventor.tech.cloud.drive.presentation.theme.harmonizedWithPrimary

@Composable
fun FileCategory.label(): String = stringResource(
    when (this) {
        FileCategory.IMAGE -> Res.string.common_category_photos
        FileCategory.VIDEO -> Res.string.common_category_videos
        FileCategory.AUDIO -> Res.string.common_category_audio
        FileCategory.DOCUMENT -> Res.string.common_category_documents
        FileCategory.BOOK -> Res.string.common_category_books
        FileCategory.ARCHIVE -> Res.string.common_category_archives
        FileCategory.APP -> Res.string.common_category_apps
        FileCategory.OTHER -> Res.string.common_category_other
    }
)

@Composable
fun FileCategory.chartColor(): Color = when (this) {
    FileCategory.IMAGE -> ChartPalette.Blue
    FileCategory.VIDEO -> ChartPalette.Violet
    FileCategory.AUDIO -> ChartPalette.Teal
    FileCategory.DOCUMENT -> ChartPalette.Amber
    FileCategory.BOOK -> ChartPalette.Brown
    FileCategory.ARCHIVE -> ChartPalette.Rose
    FileCategory.APP -> ChartPalette.Green
    FileCategory.OTHER -> ChartPalette.Slate
}.harmonizedWithPrimary()
