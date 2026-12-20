package com.drdisagree.teledrive.presentation.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drdisagree.teledrive.domain.model.ThemeColor
import com.drdisagree.teledrive.domain.model.ThemeStyle
import com.drdisagree.teledrive.presentation.platform.LocalPlatformCapabilities
import com.materialkolor.rememberDynamicColorScheme

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TeleDriveTheme(
    darkTheme: Boolean = systemDarkTheme(),
    themeColor: ThemeColor? = null,
    themeStyle: ThemeStyle = ThemeStyle.VIBRANT,
    pureBlack: Boolean = false,
    content: @Composable () -> Unit
) {
    val useSystem = themeColor == null || themeColor == ThemeColor.AUTO
    val baseScheme = (if (useSystem) platformColorScheme(darkTheme) else null)
        ?: rememberDynamicColorScheme(
            seedColor = (themeColor ?: ThemeColor.BLUE).seedColor,
            isDark = darkTheme,
            style = themeStyle.paletteStyle
        )
    val desktop = LocalPlatformCapabilities.current.usesPointerSelection
    val scheme = if (desktop) baseScheme.enterprise(darkTheme, useSystem) else baseScheme
    val colorScheme = if (darkTheme && pureBlack) scheme.toPureBlack() else scheme
    val desktopFont = LocalDesktopFont.current

    PlatformThemeSideEffects(darkTheme)

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        typography = if (desktopFont != null) Typography().withFamily(desktopFont) else TeleDriveTypography,
        shapes = if (desktop) DesktopShapes else TeleDriveShapes,
        content = content
    )
}

private val DesktopShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

internal object DashboardTokens {
    fun page(dark: Boolean) = if (dark) Color(0xFF0B0B0D) else Color(0xFFF8F8F6)
    fun card(dark: Boolean) = if (dark) Color(0xFF141417) else Color(0xFFFFFFFF)
    fun soft(dark: Boolean) = if (dark) Color(0xFF1C1C20) else Color(0xFFF1F1EF)
    fun side(dark: Boolean) = if (dark) Color(0xFF101013) else Color(0xFFF3F3F1)
    fun ink(dark: Boolean) = if (dark) Color(0xFFF3F3F5) else Color(0xFF17171A)
    fun ink2(dark: Boolean) = if (dark) Color(0xFFC4C4CA) else Color(0xFF48484D)
    fun muted(dark: Boolean) = if (dark) Color(0xFF8C8C95) else Color(0xFF66666D)
    fun line(dark: Boolean) = if (dark) Color(0x14FFFFFF) else Color(0x13000000)
    fun lineStrong(dark: Boolean) = if (dark) Color(0x29FFFFFF) else Color(0x24000000)
    fun accent(dark: Boolean) = if (dark) Color(0xFF7B96FF) else Color(0xFF3E63DD)
    fun live(dark: Boolean) = if (dark) Color(0xFF34C48B) else Color(0xFF12A150)
    fun warn(dark: Boolean) = if (dark) Color(0xFFF6B100) else Color(0xFFC98A00)
    fun down(dark: Boolean) = if (dark) Color(0xFFFF6B70) else Color(0xFFD23F45)
}

internal fun ColorScheme.enterprise(dark: Boolean, defaultAccent: Boolean) = copy(
    primary = if (defaultAccent) DashboardTokens.accent(dark) else primary,
    onPrimary = if (defaultAccent) {
        if (dark) Color(0xFF0B0B0D) else Color.White
    } else onPrimary,
    primaryContainer = if (defaultAccent) {
        DashboardTokens.accent(dark).copy(alpha = if (dark) 0.18f else 0.11f)
    } else primaryContainer,
    onPrimaryContainer = if (defaultAccent) DashboardTokens.accent(dark) else onPrimaryContainer,
    secondaryContainer = DashboardTokens.accent(dark).copy(alpha = if (dark) 0.16f else 0.09f),
    onSecondaryContainer = DashboardTokens.ink(dark),
    background = DashboardTokens.page(dark),
    surface = DashboardTokens.card(dark),
    surfaceBright = if (dark) Color(0xFF232328) else Color.White,
    surfaceDim = DashboardTokens.page(dark),
    surfaceVariant = DashboardTokens.soft(dark),
    surfaceContainerLowest = DashboardTokens.card(dark),
    surfaceContainerLow = DashboardTokens.side(dark),
    surfaceContainer = DashboardTokens.card(dark),
    surfaceContainerHigh = DashboardTokens.soft(dark),
    surfaceContainerHighest = if (dark) Color(0xFF26262C) else Color(0xFFE9E9E6),
    onBackground = DashboardTokens.ink(dark),
    onSurface = DashboardTokens.ink(dark),
    onSurfaceVariant = DashboardTokens.muted(dark),
    outline = DashboardTokens.lineStrong(dark),
    outlineVariant = DashboardTokens.line(dark),
    error = DashboardTokens.down(dark)
)
