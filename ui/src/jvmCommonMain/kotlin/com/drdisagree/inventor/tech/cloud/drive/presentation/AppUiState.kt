package com.drdisagree.inventor.tech.cloud.drive.presentation

import com.drdisagree.inventor.tech.cloud.drive.domain.model.AppTheme
import com.drdisagree.inventor.tech.cloud.drive.domain.model.AppLanguage
import com.drdisagree.inventor.tech.cloud.drive.domain.model.ThemeColor
import com.drdisagree.inventor.tech.cloud.drive.domain.model.ThemeStyle

data class AppUiState(
    val loading: Boolean = true,
    val onboardingComplete: Boolean = false,
    val theme: AppTheme = AppTheme.SYSTEM,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val themeColor: ThemeColor? = null,
    val themeStyle: ThemeStyle = ThemeStyle.VIBRANT,
    val pureBlack: Boolean = false,
    val liquidGlass: Boolean = false,
    val compactLayout: Boolean = false,
    val locked: Boolean = false
)
