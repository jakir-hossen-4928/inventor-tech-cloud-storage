package com.drdisagree.inventor.tech.cloud.drive.presentation.settings

import com.drdisagree.inventor.tech.cloud.drive.core.update.AppRelease

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class Available(val release: AppRelease) : UpdateState
}
