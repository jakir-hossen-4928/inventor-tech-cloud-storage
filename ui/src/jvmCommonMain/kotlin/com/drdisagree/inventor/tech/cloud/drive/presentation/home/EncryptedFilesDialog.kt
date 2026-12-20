package com.drdisagree.inventor.tech.cloud.drive.presentation.home

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.FocusRingHost
import com.drdisagree.inventor.tech.cloud.drive.presentation.components.glass.GlassAlertDialog
import com.drdisagree.inventor.tech.cloud.drive.resources.Res
import com.drdisagree.inventor.tech.cloud.drive.resources.home_encrypted_later
import com.drdisagree.inventor.tech.cloud.drive.resources.home_encrypted_message
import com.drdisagree.inventor.tech.cloud.drive.resources.home_encrypted_open_settings
import com.drdisagree.inventor.tech.cloud.drive.resources.home_encrypted_title
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EncryptedFilesDialog(
    count: Int,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    GlassAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.home_encrypted_title)) },
        text = { FocusRingHost { Text(pluralStringResource(Res.plurals.home_encrypted_message, count, count)) } },
        confirmButton = {
            FocusRingHost {
                Button(onClick = onOpenSettings, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(Res.string.home_encrypted_open_settings))
                }
            }
        },
        dismissButton = {
            FocusRingHost {
                OutlinedButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(Res.string.home_encrypted_later))
                }
            }
        }
    )
}
