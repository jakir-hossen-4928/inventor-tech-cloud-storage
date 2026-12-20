package com.drdisagree.inventor.tech.cloud.drive.presentation.platform

import androidx.compose.runtime.staticCompositionLocalOf
import com.drdisagree.inventor.tech.cloud.drive.core.permissions.AppPermission

fun interface PermissionRequester {

    fun request(permissions: List<AppPermission>, onDone: () -> Unit)
}

val LocalPermissionRequester = staticCompositionLocalOf<PermissionRequester> {
    error("PermissionRequester is not provided")
}
