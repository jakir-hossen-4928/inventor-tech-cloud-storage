package com.drdisagree.inventor.tech.cloud.drive.presentation.settings

import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramConnectionState
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramUser
import com.drdisagree.inventor.tech.cloud.drive.domain.model.UserPreferences
import com.drdisagree.inventor.tech.cloud.drive.domain.repository.CacheStats

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val user: TelegramUser? = null,
    val connection: TelegramConnectionState = TelegramConnectionState.CONNECTING,
    val cacheStats: CacheStats = CacheStats(0, 0, 0, 0, 0),
    val syncing: Boolean = false,
    val loading: Boolean = true
)
