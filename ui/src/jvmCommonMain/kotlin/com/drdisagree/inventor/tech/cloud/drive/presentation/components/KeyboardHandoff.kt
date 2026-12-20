package com.drdisagree.inventor.tech.cloud.drive.presentation.components

internal object KeyboardHandoff {

    var armed = false

    fun take(): Boolean = armed.also { armed = false }
}
