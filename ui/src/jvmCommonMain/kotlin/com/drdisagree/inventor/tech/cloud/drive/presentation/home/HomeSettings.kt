package com.drdisagree.inventor.tech.cloud.drive.presentation.home

import com.drdisagree.inventor.tech.cloud.drive.domain.model.DriveChannel
import com.drdisagree.inventor.tech.cloud.drive.domain.model.UserPreferences

internal data class HomeSettings(
    val prefs: UserPreferences,
    val syncing: Boolean,
    val activeDrive: DriveChannel?,
    val charging: Boolean
)
