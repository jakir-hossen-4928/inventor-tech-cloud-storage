package com.drdisagree.inventor.tech.cloud.drive.presentation.home

import com.drdisagree.inventor.tech.cloud.drive.presentation.components.ConnectionIndicator
import org.jetbrains.compose.resources.StringResource

internal data class ConnectionStatus(
    val indicator: ConnectionIndicator,
    val labelRes: StringResource
)
