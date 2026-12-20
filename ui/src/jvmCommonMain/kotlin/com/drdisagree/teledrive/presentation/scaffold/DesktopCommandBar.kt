package com.drdisagree.teledrive.presentation.scaffold

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.drdisagree.teledrive.presentation.theme.DashboardTokens
import com.drdisagree.teledrive.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DesktopCommandBar(
    onToggleSidebar: () -> Unit,
    onSearch: (String) -> Unit,
    onUpload: (() -> Unit)?,
    onNewFolder: (() -> Unit)?,
    onUploadFolder: (() -> Unit)? = null,
    onNewNote: (() -> Unit)? = null,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSettings: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var searchFocused by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    val palette = MaterialTheme.colorScheme
    val dark = palette.background.luminance() < 0.5f
    val search = stringResource(Res.string.desktop_search_hint)
    val upload = stringResource(Res.string.desktop_upload)
    val newFolder = stringResource(Res.string.files_new_folder)
    Surface(color = palette.surface) {
        Column {
            BoxWithConstraints(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                val showLabels = maxWidth >= 600.dp
                val showThemeAndSettings = maxWidth >= 350.dp
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onToggleSidebar,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Menu,
                            stringResource(Res.string.desktop_toggle_sidebar),
                            modifier = Modifier.size(18.dp),
                            tint = DashboardTokens.ink2(dark)
                        )
                    }
                    Surface(
                        modifier = Modifier.weight(1f).height(38.dp),
                        shape = MaterialTheme.shapes.small,
                        color = if (searchFocused) DashboardTokens.card(dark) else DashboardTokens.soft(dark),
                        border = BorderStroke(
                            1.dp,
                            if (searchFocused) DashboardTokens.accent(dark) else palette.outlineVariant
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            IconButton(
                                onClick = { onSearch(query.trim()) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Search,
                                    search,
                                    modifier = Modifier.size(16.dp),
                                    tint = palette.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(2.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (query.isEmpty()) {
                                    Text(
                                        text = search,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = query,
                                    onValueChange = { query = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = palette.onSurface
                                    ),
                                    cursorBrush = SolidColor(DashboardTokens.accent(dark)),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { onSearch(query.trim()) }),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { searchFocused = it.isFocused }
                                )
                            }
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = { query = "" },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Close,
                                        stringResource(Res.string.desktop_clear_search),
                                        modifier = Modifier.size(15.dp),
                                        tint = palette.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    if (onUpload != null && showThemeAndSettings) {
                        if (showLabels) {
                            Button(
                                onClick = onUpload,
                                modifier = Modifier.height(38.dp),
                                shape = MaterialTheme.shapes.small,
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DashboardTokens.accent(dark),
                                    contentColor = if (dark) Color(0xFF0B0B0D) else Color.White
                                )
                            ) {
                                Icon(Icons.Outlined.Add, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(upload, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                            }
                        } else {
                            IconButton(onClick = onUpload, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Outlined.Add, upload, Modifier.size(18.dp))
                            }
                        }
                    }
                    if (onNewFolder != null && showThemeAndSettings) {
                        if (showLabels) {
                            OutlinedButton(
                                onClick = onNewFolder,
                                modifier = Modifier.height(38.dp),
                                shape = MaterialTheme.shapes.small,
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                border = BorderStroke(1.dp, palette.outlineVariant),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = DashboardTokens.ink(dark)
                                )
                            ) {
                                Icon(Icons.Outlined.CreateNewFolder, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(newFolder, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                            }
                        } else {
                            IconButton(onClick = onNewFolder, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Outlined.CreateNewFolder, newFolder, Modifier.size(18.dp))
                            }
                        }
                    }
                    if (showThemeAndSettings) {
                        IconButton(onClick = onToggleTheme, modifier = Modifier.size(36.dp)) {
                            Icon(
                                if (darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                stringResource(Res.string.desktop_toggle_theme),
                                modifier = Modifier.size(18.dp),
                                tint = DashboardTokens.ink2(dark)
                            )
                        }
                        IconButton(onClick = onSettings, modifier = Modifier.size(36.dp)) {
                            Icon(
                                Icons.Outlined.Settings,
                                stringResource(Res.string.nav_settings),
                                modifier = Modifier.size(18.dp),
                                tint = DashboardTokens.ink2(dark)
                            )
                        }
                    }
                    if (!showThemeAndSettings || onUploadFolder != null || onNewNote != null) {
                        Box {
                            IconButton(onClick = { expanded = true }, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    Icons.Outlined.MoreHoriz,
                                    stringResource(Res.string.common_actions),
                                    modifier = Modifier.size(18.dp),
                                    tint = DashboardTokens.ink2(dark)
                                )
                            }
                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                val actions = buildList {
                                    if (!showThemeAndSettings) {
                                        onUpload?.let { add(Res.string.desktop_upload to it) }
                                        onNewFolder?.let { add(Res.string.files_new_folder to it) }
                                        add(Res.string.desktop_toggle_theme to onToggleTheme)
                                        add(Res.string.nav_settings to onSettings)
                                    }
                                    onUploadFolder?.let { add(Res.string.files_add_folder to it) }
                                    onNewNote?.let { add(Res.string.note_new to it) }
                                }
                                for ((label, action) in actions) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(label)) },
                                        onClick = {
                                            expanded = false
                                            action()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = palette.outlineVariant)
        }
    }
}
