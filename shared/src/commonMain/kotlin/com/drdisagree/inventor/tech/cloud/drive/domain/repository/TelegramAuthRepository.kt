package com.drdisagree.inventor.tech.cloud.drive.domain.repository

import com.drdisagree.inventor.tech.cloud.drive.core.common.AppResult
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramAuthState
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramConnectionState
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramCredentials
import com.drdisagree.inventor.tech.cloud.drive.core.telegram.TelegramUser
import com.drdisagree.inventor.tech.cloud.drive.domain.model.CountryList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface TelegramAuthRepository {

    val authState: StateFlow<TelegramAuthState>

    val sessionRevoked: Flow<Unit>

    val connectionState: StateFlow<TelegramConnectionState>

    fun hasCredentials(): Flow<Boolean>

    suspend fun configure(credentials: TelegramCredentials): AppResult<Unit>

    suspend fun startFromStoredCredentials(): AppResult<Boolean>

    suspend fun countries(): AppResult<CountryList>

    suspend fun submitPhoneNumber(phoneNumber: String): AppResult<Unit>

    suspend fun requestQrCodeAuthentication(): AppResult<Unit>

    suspend fun restartAuthentication(): AppResult<Unit>

    suspend fun submitEmailAddress(email: String): AppResult<Unit>

    suspend fun submitEmailCode(code: String): AppResult<Unit>

    suspend fun submitCode(code: String): AppResult<Unit>

    suspend fun submitPassword(password: String): AppResult<Unit>

    suspend fun resendCode(): AppResult<Unit>

    suspend fun logout(): AppResult<Unit>

    suspend fun getCurrentUser(): AppResult<TelegramUser>
}
