package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class JourneyExtraColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val captionFill: Color,
    val captionInk: Color,
    val cardBorder: Color,
    val hardShadow: Color,
    val inkStroke: Color,
    val inkOnAccent: Color,
    val surfaceElevated: Color,
    val textMuted: Color,
    val codeBackground: Color,
    val codeText: Color,
    val halftoneDot: Color,
    val streakIcon: Color,
    val highlightYellow: Color,
    val badgeCyan: Color,
    val badgeBlush: Color,
    val badgePeriwinkle: Color,
    val popPalette: List<Color>,
    val isDark: Boolean
) {
    fun weekAccent(weekNumber: Int): Color = popPalette[(weekNumber - 1).mod(popPalette.size)]
    fun contrastInkOn(background: Color): Color =
        if (background.luminance() > 0.25f) ComicInkBlack else ComicPureWhite
}

private val LightExtraColors = JourneyExtraColors(
    success = ComicGreen,
    successContainer = ComicGreenSoft,
    warning = ComicYellow,
    warningContainer = ComicYellowSoft,
    captionFill = ComicYellow,
    captionInk = ComicInkBlack,
    cardBorder = ComicInkBlack,
    hardShadow = ComicInkBlack,
    inkStroke = ComicInkBlack,
    inkOnAccent = ComicInkBlack,
    surfaceElevated = LightSurfaceElevated,
    textMuted = LightTextMuted,
    codeBackground = LightCodeBackground,
    codeText = LightCodeText,
    halftoneDot = ComicInkBlack.copy(alpha = 0.085f),
    streakIcon = ComicCoral,
    highlightYellow = ComicYellow,
    badgeCyan = ComicCyan,
    badgeBlush = ComicBlush,
    badgePeriwinkle = ComicPeriwinkle,
    popPalette = listOf(ComicYellow, ComicCyan, ComicGreen, ComicCoral, ComicPeriwinkle, ComicBlush),
    isDark = false
)

private val DarkExtraColors = JourneyExtraColors(
    success = DarkComicGreen,
    successContainer = DarkComicGreenSoft,
    warning = DarkComicYellow,
    warningContainer = DarkComicYellowSoft,
    captionFill = DarkComicYellow,
    captionInk = ComicInkBlack,
    cardBorder = DarkBorder,
    hardShadow = DarkShadow,
    inkStroke = Color(0xFF0A0B0E),
    inkOnAccent = ComicInkBlack,
    surfaceElevated = DarkSurfaceElevated,
    textMuted = DarkTextMuted,
    codeBackground = DarkCodeBackground,
    codeText = DarkCodeText,
    halftoneDot = Color(0xFFFFD60A).copy(alpha = 0.075f),
    streakIcon = DarkComicCoral,
    highlightYellow = DarkComicYellow,
    badgeCyan = DarkComicCyan,
    badgeBlush = DarkComicBlush,
    badgePeriwinkle = DarkComicPeriwinkle,
    popPalette = listOf(
        DarkComicYellow,
        DarkComicCyan,
        DarkComicGreen,
        DarkComicCoral,
        DarkComicPeriwinkle,
        DarkComicBlush
    ),
    isDark = true
)

val LocalJourneyExtraColors = staticCompositionLocalOf { LightExtraColors }

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkSurfaceVariant,
    error = DarkError,
    errorContainer = DarkErrorContainer,
    onError = Color(0xFF1A0B0A),
    onErrorContainer = DarkError
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightSurfaceVariant,
    error = LightError,
    errorContainer = LightErrorContainer,
    onError = ComicPureWhite,
    onErrorContainer = LightError
)

val JourneyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

object JourneyTheme {
    val extraColors: JourneyExtraColors
        @Composable
        @ReadOnlyComposable
        get() = LocalJourneyExtraColors.current
}

@Composable
fun AiEngineerJourneyTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalJourneyExtraColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = JourneyTypography,
            shapes = JourneyShapes,
            content = content
        )
    }
}
