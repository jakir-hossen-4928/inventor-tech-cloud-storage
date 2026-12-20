package com.drdisagree.inventor.tech.cloud.drive.data.repository

import com.drdisagree.inventor.tech.cloud.drive.core.publish.PublishScheduler

internal class CountingScheduler : PublishScheduler {
    var kicks = 0
    override fun kick() {
        kicks++
    }
}
