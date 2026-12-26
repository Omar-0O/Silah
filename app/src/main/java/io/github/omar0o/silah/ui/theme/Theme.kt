package io.github.omar0o.silah.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

// ─────────────────────────────────────────────────────────────────────────────
// Silah (صِلَة) Design System v2.1 — Material 3 Color Schemes (Figma 0:1)
// ─────────────────────────────────────────────────────────────────────────────

private val SilaDarkColorScheme = darkColorScheme(
    primary = SilahPrimaryDark,
    onPrimary = SilahOnPrimaryDark,
    primaryContainer = SilahPrimaryContainerDark,
    onPrimaryContainer = SilahOnPrimaryContainerDark,
    secondary = SilahSecondaryDark,
    onSecondary = SilahOnSecondaryDark,
    secondaryContainer = SilahSecondaryContainerDark,
    onSecondaryContainer = SilahOnSecondaryContainerDark,
    tertiary = SilahTertiaryDark,
    onTertiary = SilahOnTertiaryDark,
    tertiaryContainer = SilahTertiaryContainerDark,
    onTertiaryContainer = SilahOnTertiaryContainerDark,
    background = SilahSurfaceDark,
    onBackground = SilahOnSurfaceDark,
    surface = SilahSurfaceDark,
    onSurface = SilahOnSurfaceDark,
    surfaceVariant = SilahSurfaceContainerDark,
    onSurfaceVariant = SilahOnSurfaceVariantDark,
    surfaceContainerLowest = SilahSurfaceContainerLowestDark,
    surfaceContainerLow = SilahSurfaceContainerLowDark,
    surfaceContainer = SilahSurfaceContainerDark,
    surfaceContainerHigh = SilahSurfaceContainerHighDark,
    surfaceContainerHighest = SilahSurfaceContainerHighestDark,
    outline = SilahOutlineDark,
    outlineVariant = SilahOutlineVariantDark,
    error = SilahErrorDark,
    onError = SilahOnErrorDark,
    errorContainer = SilahErrorContainerDark,
    onErrorContainer = SilahOnErrorContainerDark
)

private val SilaLightColorScheme = lightColorScheme(
    primary = SilahPrimaryLight,
    onPrimary = SilahOnPrimaryLight,
    primaryContainer = SilahPrimaryContainerLight,
    onPrimaryContainer = SilahOnPrimaryContainerLight,
    secondary = SilahSecondaryLight,
    onSecondary = SilahOnSecondaryLight,
    secondaryContainer = SilahSecondaryContainerLight,
    onSecondaryContainer = SilahOnSecondaryContainerLight,
    tertiary = SilahTertiaryLight,
    onTertiary = SilahOnTertiaryLight,
    tertiaryContainer = SilahTertiaryContainerLight,
    onTertiaryContainer = SilahOnTertiaryContainerLight,
    background = SilahSurfaceLight,
    onBackground = SilahOnSurfaceLight,
    surface = SilahSurfaceLight,
    onSurface = SilahOnSurfaceLight,
    surfaceVariant = SilahSurfaceContainerLowLight,
    onSurfaceVariant = SilahOnSurfaceVariantLight,
    surfaceContainerLowest = SilahSurfaceContainerLowestLight,
    surfaceContainerLow = SilahSurfaceContainerLowLight,
    surfaceContainer = SilahSurfaceContainerLight,
    surfaceContainerHigh = SilahSurfaceContainerHighLight,
    surfaceContainerHighest = SilahSurfaceContainerHighestLight,
    outline = SilahOutlineLight,
    outlineVariant = SilahOutlineVariantLight,
    error = SilahErrorLight,
    onError = SilahOnErrorLight,
    errorContainer = SilahErrorContainerLight,
    onErrorContainer = SilahOnErrorContainerLight
)

val LocalSilaExtendedColors = staticCompositionLocalOf { SilaLightExtendedColors }

/**
 * Convenience accessor for Silah Design System v2.1 extended tokens.
 */
object SilaTheme {
    val extendedColors: SilaExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSilaExtendedColors.current

    val spacing: SilaSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSilaSpacing.current

    val shapes: SilaShapeTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalSilaShapes.current
}

@Composable
fun SilaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontOption: SilaFontOption = SilaFontOption.ALMARAI,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> SilaDarkColorScheme
        else -> SilaLightColorScheme
    }

    val extendedColors = if (darkTheme) SilaDarkExtendedColors else SilaLightExtendedColors
    val spacing = SilaSpacing()
    val shapes = SilaShapeTokens()
    val dynamicTypography = getTypography(fontOption.toFontFamily())

    CompositionLocalProvider(
        LocalSilaExtendedColors provides extendedColors,
        LocalSilaSpacing provides spacing,
        LocalSilaShapes provides shapes
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = dynamicTypography,
            shapes = shapes.toMaterialShapes(),
            content = content
        )
    }
}
