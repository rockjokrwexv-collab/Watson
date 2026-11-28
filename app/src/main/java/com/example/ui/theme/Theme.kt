package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.PilotThemeMode

val LocalThemeMode = compositionLocalOf { PilotThemeMode.DEEP_LIQUID }
val LocalIsDaylightTheme = compositionLocalOf { false }

private val PilotGlassDarkColorScheme = darkColorScheme(
    primary = SkyAccent,
    onPrimary = ObsidianBg,
    primaryContainer = DeepSlateSurface,
    onPrimaryContainer = InkPrimary,
    secondary = LavenderAccent,
    onSecondary = ObsidianBg,
    tertiary = GeminiCyan,
    background = ObsidianBg,
    onBackground = InkPrimary,
    surface = DeepSlateSurface,
    onSurface = InkPrimary,
    surfaceVariant = DeepSlateSurface,
    onSurfaceVariant = InkMuted,
    outline = RimSubtle,
    error = ErrorInk,
    onError = ObsidianBg,
    errorContainer = ErrorSurface,
    onErrorContainer = ErrorInk
)

private val PilotGlassDaylightColorScheme = lightColorScheme(
    primary = DaylightCrimson,
    onPrimary = Color.White,
    primaryContainer = DaylightSurface,
    onPrimaryContainer = DaylightInkPrimary,
    secondary = DaylightRuby,
    onSecondary = Color.White,
    tertiary = GeminiBlue,
    background = DaylightBg,
    onBackground = DaylightInkPrimary,
    surface = Color.White,
    onSurface = DaylightInkPrimary,
    surfaceVariant = DaylightSurface,
    onSurfaceVariant = DaylightInkMuted,
    outline = Color(0x55B91C1C),
    error = DaylightErrorInk,
    onError = Color.White,
    errorContainer = DaylightErrorSurface,
    onErrorContainer = DaylightErrorInk
)

private val PilotGlassTitanColorScheme = darkColorScheme(
    primary = TitanOlivePrimary,
    onPrimary = TitanCharcoalBg,
    primaryContainer = TitanCharcoalSurface,
    onPrimaryContainer = TitanParchmentInk,
    secondary = TitanParchmentTrim,
    onSecondary = TitanCharcoalBg,
    tertiary = TitanOliveBright,
    onTertiary = TitanCharcoalBg,
    background = TitanCharcoalBg,
    onBackground = TitanParchmentInk,
    surface = TitanCharcoalSurface,
    onSurface = TitanParchmentInk,
    surfaceVariant = TitanCharcoalElevated,
    onSurfaceVariant = TitanParchmentMuted,
    outline = TitanOliveMuted,
    error = TitanErrorInk,
    onError = TitanCharcoalBg,
    errorContainer = TitanErrorSurface,
    onErrorContainer = TitanErrorInk
)

@Composable
fun PilotGlassTheme(
    isTamil: Boolean = false,
    themeMode: PilotThemeMode = PilotThemeMode.DEEP_LIQUID,
    content: @Composable () -> Unit
) {
    val isDaylight = themeMode == PilotThemeMode.DAYLIGHT
    val isTitan = themeMode == PilotThemeMode.TITAN
    val colorScheme = when (themeMode) {
        PilotThemeMode.DEEP_LIQUID -> PilotGlassDarkColorScheme
        PilotThemeMode.DAYLIGHT -> PilotGlassDaylightColorScheme
        PilotThemeMode.TITAN -> PilotGlassTitanColorScheme
    }

    CompositionLocalProvider(
        LocalThemeMode provides themeMode,
        LocalIsDaylightTheme provides isDaylight
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildPilotTypography(isTamil = isTamil, isTitan = isTitan),
            content = content
        )
    }
}
