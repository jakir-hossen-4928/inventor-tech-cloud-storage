package com.drdisagree.inventor.tech.cloud.drive.data.repository

import com.drdisagree.inventor.tech.cloud.drive.core.files.AppStoragePaths
import com.drdisagree.inventor.tech.cloud.drive.testing.unused
import java.io.File

internal class FakeStoragePaths : AppStoragePaths by unused() {
    private val root = File.createTempFile("inventor-tech-cloud-drive-paths", "").also {
        it.delete()
        it.mkdirs()
    }
    override val cacheDir: File = File(root, "cache").also { it.mkdirs() }
    override val filesDir: File = File(root, "files").also { it.mkdirs() }
}
