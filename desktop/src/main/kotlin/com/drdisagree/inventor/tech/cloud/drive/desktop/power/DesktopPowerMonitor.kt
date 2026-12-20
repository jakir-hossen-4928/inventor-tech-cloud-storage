package com.drdisagree.inventor.tech.cloud.drive.desktop.power

import com.drdisagree.inventor.tech.cloud.drive.core.power.PowerMonitor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class DesktopPowerMonitor : PowerMonitor {
    override val charging: Flow<Boolean> = flowOf(true)
    override fun isCharging(): Boolean = true
}
