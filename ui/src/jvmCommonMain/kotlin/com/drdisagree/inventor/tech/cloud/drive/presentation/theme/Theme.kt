package com.drdisagree.inventor.tech.cloud.drive.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drdisagree.inventor.tech.cloud.drive.domain.model.ThemeColor
import com.drdisagree.inventor.tech.cloud.drive.domain.model.ThemeStyle
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.LocalPlatformCapabilities
import com.materialkolor.rememberDynamicColorScheme

@Immutable
data class EnterpriseColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceSecondary: Color,
    val surfaceTertiary: Color,
    val sidebar: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val border: Color,
    val borderStrong: Color,
    val accent: Color,
    val onAccent: Color,
    val hover: Color,
    val selected: Color,
    val selectedBorder: Color,
    val success: Color,
    val warning: Color,
    val error: Color
)

val LightEnterpriseColors = EnterpriseColors(
    isDark = false,
    background = Color(0xFFF6F8FC),
    surface = Color(0xFFFFFFFF),
    surfaceSecondary = Color(0xFFF1F5F9),
    surfaceTertiary = Color(0xFFE8EEF5),
    sidebar = Color(0xFFF1F5F9),
    textPrimary = Color(0xFF111827),
    textSecondary = Color(0xFF475569),
    textMuted = Color(0xFF64748B),
    border = Color(0xFFE2E8F0),
    borderStrong = Color(0xFFCBD5E1),
    accent = Color(0xFF2563EB),
    onAccent = Color(0xFFFFFFFF),
    hover = Color(0xFFEAF0FA),
    selected = Color(0xFFDBEAFE),
    selectedBorder = Color(0xFFBFDBFE),
    success = Color(0xFF15803D),
    warning = Color(0xFFB45309),
    error = Color(0xFFDC2626)
)

val DarkEnterpriseColors = EnterpriseColors(
    isDark = true,
    background = Color(0xFF0B1018),
    surface = Color(0xFF111827),
    surfaceSecondary = Color(0xFF182230),
    surfaceTertiary = Color(0xFF1F2B3D),
    sidebar = Color(0xFF0E1420),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFFA1AFC2),
    textMuted = Color(0xFF7E8FA6),
    border = Color(0xFF293548),
    borderStrong = Color(0xFF3B4B63),
    accent = Color(0xFF60A5FA),
    onAccent = Color(0xFF0B1018),
    hover = Color(0xFF1E293B),
    selected = Color(0xFF172E50),
    selectedBorder = Color(0xFF254A82),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    error = Color(0xFFF87171)
)

val LocalEnterpriseColors = staticCompositionLocalOf { LightEnterpriseColors }

object EnterpriseTheme {
    val colors: EnterpriseColors
        @Composable
        @ReadOnlyComposable
        get() = LocalEnterpriseColors.current
}

fun enterpriseColors(dark: Boolean): EnterpriseColors =
    if (dark) DarkEnterpriseColors else LightEnterpriseColors

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InventorTechCloudDriveTheme(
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
    val tokens = enterpriseColors(darkTheme).let {
        if (darkTheme && pureBlack) {
            it.copy(
                background = Color.Black,
                sidebar = Color(0xFF05070B),
                surface = Color(0xFF0A0F17)
            )
        } else it
    }.let {
        if (!useSystem) {
            it.copy(accent = colorScheme.primary, onAccent = colorScheme.onPrimary)
        } else it
    }
    val desktopFont = LocalDesktopFont.current

    PlatformThemeSideEffects(darkTheme)

    CompositionLocalProvider(LocalEnterpriseColors provides tokens) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            typography = if (desktopFont != null) Typography().withFamily(desktopFont) else InventorTechCloudDriveTypography,
            shapes = if (desktop) DesktopShapes else InventorTechCloudDriveShapes,
            content = content
        )
    }
}

private val DesktopShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

internal object DashboardTokens {
    fun page(dark: Boolean) = enterpriseColors(dark).background
    fun card(dark: Boolean) = enterpriseColors(dark).surface
    fun soft(dark: Boolean) = enterpriseColors(dark).surfaceSecondary
    fun side(dark: Boolean) = enterpriseColors(dark).sidebar
    fun ink(dark: Boolean) = enterpriseColors(dark).textPrimary
    fun ink2(dark: Boolean) = enterpriseColors(dark).textSecondary
    fun muted(dark: Boolean) = enterpriseColors(dark).textMuted
    fun line(dark: Boolean) = enterpriseColors(dark).border
    fun lineStrong(dark: Boolean) = enterpriseColors(dark).borderStrong
    fun accent(dark: Boolean) = enterpriseColors(dark).accent
    fun live(dark: Boolean) = enterpriseColors(dark).success
    fun warn(dark: Boolean) = enterpriseColors(dark).warning
    fun down(dark: Boolean) = enterpriseColors(dark).error
}

internal fun ColorScheme.enterprise(dark: Boolean, defaultAccent: Boolean): ColorScheme {
    val t = enterpriseColors(dark)
    return copy(
        primary = if (defaultAccent) t.accent else primary,
        onPrimary = if (defaultAccent) t.onAccent else onPrimary,
        primaryContainer = if (defaultAccent) t.selected else primaryContainer,
        onPrimaryContainer = if (defaultAccent) t.accent else onPrimaryContainer,
        secondary = t.textSecondary,
        onSecondary = t.surface,
        secondaryContainer = t.selected,
        onSecondaryContainer = t.textPrimary,
        tertiary = t.warning,
        onTertiary = t.surface,
        background = t.background,
        onBackground = t.textPrimary,
        surface = t.surface,
        onSurface = t.textPrimary,
        surfaceBright = t.surfaceTertiary,
        surfaceDim = t.background,
        surfaceVariant = t.surfaceSecondary,
        onSurfaceVariant = t.textSecondary,
        surfaceContainerLowest = t.surface,
        surfaceContainerLow = t.sidebar,
        surfaceContainer = t.surface,
        surfaceContainerHigh = t.surfaceSecondary,
        surfaceContainerHighest = t.surfaceTertiary,
        outline = t.borderStrong,
        outlineVariant = t.border,
        error = t.error,
        onError = if (dark) Color(0xFF0B1018) else Color.White,
        errorContainer = t.error.copy(alpha = if (dark) 0.18f else 0.10f),
        onErrorContainer = t.error
    )
}
