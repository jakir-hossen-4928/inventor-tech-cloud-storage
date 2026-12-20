package com.drdisagree.inventor.tech.cloud.drive.core.files

/** Asks for platform consent where deleting requires it. */
interface LocalCopyDeleter {

    fun delete(paths: List<String>): LocalCleanup

    fun needsUserConsent(): Boolean

    fun isGone(path: String): Boolean
}
