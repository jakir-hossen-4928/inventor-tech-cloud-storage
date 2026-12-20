package com.drdisagree.inventor.tech.cloud.drive.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.drdisagree.inventor.tech.cloud.drive.domain.model.LauncherIcon
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.HorizontalScrollbar
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.horizontalFadingEdges
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.wheelToHorizontalScroll
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.LauncherIconOptions
import com.drdisagree.inventor.tech.cloud.drive.presentation.settings.components.LauncherIconTile
import org.jetbrains.compose.resources.stringResource

@Composable
fun LauncherIconPicker(
    options: LauncherIconOptions,
    labels: Map<LauncherIcon, String>,
    selected: LauncherIcon,
    onSelect: (LauncherIcon) -> Unit
) {
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = options.icons.indexOf(selected).coerceAtLeast(0)
    )
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Text(
            text = stringResource(options.note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(8.dp))
        Column {
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalFadingEdges(listState)
                    .wheelToHorizontalScroll(listState)
            ) {
                items(options.icons, key = { it.name }) { icon ->
                    LauncherIconTile(
                        options = options,
                        icon = icon,
                        label = labels[icon].orEmpty(),
                        selected = icon == selected,
                        onClick = { onSelect(icon) }
                    )
                }
            }
            HorizontalScrollbar(listState)
        }
    }
}
