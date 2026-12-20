package com.drdisagree.inventor.tech.cloud.drive.domain.repository

interface PlaybackPositionRepository {

    suspend fun resumePosition(fileId: String): Long

    fun save(fileId: String, positionMs: Long, durationMs: Long)
}
