package com.drdisagree.inventor.tech.cloud.drive.presentation.note.components

import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.IconTooltip
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ToolbarButton(
    icon: ImageVector,
    labelRes: StringResource,
    enabled: Boolean,
    onClick: () -> Unit
) {
    IconTooltip(label = stringResource(labelRes)) {
        FilledTonalIconButton(onClick = onClick, enabled = enabled) {
            Icon(icon, contentDescription = stringResource(labelRes))
        }
    }
}
