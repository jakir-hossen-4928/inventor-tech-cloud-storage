package com.drdisagree.inventor.tech.cloud.drive.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun FolderGlyph(
    icon: String?,
    modifier: Modifier = Modifier,
    defaultTint: Color = MaterialTheme.colorScheme.primary
) {
    val style = FolderIcons.styleOf(icon)
    Icon(
        imageVector = style?.icon ?: Icons.Filled.Folder,
        contentDescription = null,
        tint = style?.color ?: defaultTint,
        modifier = modifier
    )
}
